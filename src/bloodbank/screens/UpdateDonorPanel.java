package bloodbank.screens;

import bloodbank.database.ConnectionProvider;
import bloodbank.database.StockHelper;
import bloodbank.util.MessageBox;
import bloodbank.util.UIStyle;
import bloodbank.util.Validator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Screen for updating the details of an existing donor.
 */
public class UpdateDonorPanel extends BasePanel {

    private JTextField idField;
    private JButton backButton;
    private JButton searchButton;

    private JTextField nameField;
    private JTextField ageField;
    private JTextField contactField;
    private JComboBox<String> bloodGroupBox;
    private JTextField cityField;
    private JComboBox<String> availabilityBox;
    private JButton updateButton;

    /** ID of the loaded donor, or -1 if none is loaded. */
    private int loadedDonorId = -1;

    public UpdateDonorPanel() {
        super("Update Donor Details", "Find a donor by ID and edit the information", MENU_DONORS);

        idField = UIStyle.createTextField();
        searchButton = UIStyle.createSecondaryButton("Search");
        searchButton.addActionListener(this);

        JPanel idRow = new JPanel(new BorderLayout(10, 0));
        idRow.setOpaque(false);
        idRow.add(idField, BorderLayout.CENTER);
        idRow.add(searchButton, BorderLayout.EAST);

        nameField = UIStyle.createTextField();
        ageField = UIStyle.createTextField();
        contactField = UIStyle.createTextField();
        bloodGroupBox = UIStyle.createComboBox(StockHelper.BLOOD_GROUPS);
        cityField = UIStyle.createTextField();
        availabilityBox = UIStyle.createComboBox(new String[]{"Available", "Not Available"});

        JPanel form = UIStyle.createFormPanel();
        UIStyle.addFormRow(form, "Donor ID", idRow);
        UIStyle.addFormRow(form, "Full Name", nameField);
        UIStyle.addFormRow(form, "Age", ageField);
        UIStyle.addFormRow(form, "Contact Number", contactField);
        UIStyle.addFormRow(form, "Blood Group", bloodGroupBox);
        UIStyle.addFormRow(form, "City / Location", cityField);
        UIStyle.addFormRow(form, "Availability", availabilityBox);

        updateButton = UIStyle.createPrimaryButton("Update Donor");
        updateButton.addActionListener(this);

        backButton = UIStyle.createSecondaryButton("Back to Donor List");
        backButton.addActionListener(this);

        JPanel card = UIStyle.createCard("Edit Donor",
                "Enter the Donor ID and click Search. Then change the details and click Update.");
        card.setPreferredSize(new Dimension(580, 520));
        card.add(form, BorderLayout.CENTER);
        card.add(UIStyle.createButtonRow(backButton, updateButton), BorderLayout.SOUTH);

        showInCenter(card);
        setFormEnabled(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backButton) {
            openScreen(new AllDonorsPanel());
        } else if (e.getSource() == searchButton) {
            searchDonor();
        } else if (e.getSource() == updateButton) {
            updateDonor();
        }
    }

    /** Loads the donor with the typed ID into the form. */
    private void searchDonor() {
        String idText = idField.getText().trim();
        if (!Validator.isNumber(idText)) {
            MessageBox.showWarning(this, "Please enter a valid Donor ID (a number).");
            return;
        }

        String sql = "SELECT * FROM donors WHERE donor_id = ?";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(idText));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    loadedDonorId = rs.getInt("donor_id");
                    nameField.setText(rs.getString("name"));
                    ageField.setText(String.valueOf(rs.getInt("age")));
                    contactField.setText(rs.getString("contact"));
                    bloodGroupBox.setSelectedItem(rs.getString("blood_group"));
                    cityField.setText(rs.getString("city"));
                    availabilityBox.setSelectedItem(rs.getString("availability"));
                    setFormEnabled(true);
                } else {
                    MessageBox.showWarning(this, "No donor found with ID " + idText + ".");
                    clearForm();
                }
            }

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    /** Saves the changed information. */
    private void updateDonor() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String contact = contactField.getText().trim();
        String city = cityField.getText().trim();

        if (Validator.isEmpty(name) || Validator.isEmpty(city)) {
            MessageBox.showWarning(this, "Name and city cannot be empty.");
            return;
        }
        if (!Validator.isNumber(ageText) || !Validator.isValidDonorAge(Integer.parseInt(ageText))) {
            MessageBox.showWarning(this, "Donor age must be a number between 18 and 65.");
            return;
        }
        if (!Validator.isValidContact(contact)) {
            MessageBox.showWarning(this, "Contact number must be 11 digits and start with 01.");
            return;
        }

        String sql = "UPDATE donors SET name = ?, age = ?, contact = ?, blood_group = ?, "
                + "city = ?, availability = ? WHERE donor_id = ?";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, Integer.parseInt(ageText));
            ps.setString(3, contact);
            ps.setString(4, (String) bloodGroupBox.getSelectedItem());
            ps.setString(5, city);
            ps.setString(6, (String) availabilityBox.getSelectedItem());
            ps.setInt(7, loadedDonorId);
            ps.executeUpdate();

            MessageBox.showInfo(this, "Donor details updated successfully.");
            clearForm();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    /** Locks or unlocks the input fields. */
    private void setFormEnabled(boolean enabled) {
        nameField.setEnabled(enabled);
        ageField.setEnabled(enabled);
        contactField.setEnabled(enabled);
        bloodGroupBox.setEnabled(enabled);
        cityField.setEnabled(enabled);
        availabilityBox.setEnabled(enabled);
        updateButton.setEnabled(enabled);
    }

    private void clearForm() {
        loadedDonorId = -1;
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        contactField.setText("");
        cityField.setText("");
        bloodGroupBox.setSelectedIndex(0);
        availabilityBox.setSelectedIndex(0);
        setFormEnabled(false);
    }
}
