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
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Screen for registering a new donor.
 */
public class AddDonorPanel extends BasePanel {

    private JTextField nameField;
    private JTextField ageField;
    private JTextField contactField;
    private JComboBox<String> bloodGroupBox;
    private JTextField cityField;
    private JComboBox<String> availabilityBox;
    private JButton backButton;
    private JButton saveButton;
    private JButton clearButton;

    public AddDonorPanel() {
        super("Add New Donor", "Register a new blood donor", MENU_DONORS);

        nameField = UIStyle.createTextField();
        ageField = UIStyle.createTextField();
        contactField = UIStyle.createTextField();
        bloodGroupBox = UIStyle.createComboBox(StockHelper.BLOOD_GROUPS);
        cityField = UIStyle.createTextField();
        availabilityBox = UIStyle.createComboBox(new String[]{"Available", "Not Available"});

        JPanel form = UIStyle.createFormPanel();
        UIStyle.addFormRow(form, "Full Name", nameField);
        UIStyle.addFormRow(form, "Age", ageField);
        UIStyle.addFormRow(form, "Contact Number", contactField);
        UIStyle.addFormRow(form, "Blood Group", bloodGroupBox);
        UIStyle.addFormRow(form, "City / Location", cityField);
        UIStyle.addFormRow(form, "Availability", availabilityBox);

        saveButton = UIStyle.createPrimaryButton("Save Donor");
        clearButton = UIStyle.createSecondaryButton("Clear");
        saveButton.addActionListener(this);
        clearButton.addActionListener(this);

        backButton = UIStyle.createSecondaryButton("Back to Donor List");
        backButton.addActionListener(this);

        JPanel card = UIStyle.createCard("Donor Information",
                "Age must be 18 - 65. Contact number must be 11 digits (01XXXXXXXXX).");
        card.setPreferredSize(new Dimension(560, 470));
        card.add(form, BorderLayout.CENTER);
        card.add(UIStyle.createButtonRow(backButton, clearButton, saveButton), BorderLayout.SOUTH);

        showInCenter(card);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backButton) {
            openScreen(new AllDonorsPanel());
        } else if (e.getSource() == saveButton) {
            saveDonor();
        } else if (e.getSource() == clearButton) {
            clearForm();
        }
    }

    /** Checks the form and inserts the donor into the database. */
    private void saveDonor() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String contact = contactField.getText().trim();
        String bloodGroup = (String) bloodGroupBox.getSelectedItem();
        String city = cityField.getText().trim();
        String availability = (String) availabilityBox.getSelectedItem();

        if (Validator.isEmpty(name) || Validator.isEmpty(ageText)
                || Validator.isEmpty(contact) || Validator.isEmpty(city)) {
            MessageBox.showWarning(this, "Please fill in all the fields.");
            return;
        }
        if (!Validator.isNumber(ageText)) {
            MessageBox.showWarning(this, "Age must be a number.");
            return;
        }
        int age = Integer.parseInt(ageText);
        if (!Validator.isValidDonorAge(age)) {
            MessageBox.showWarning(this, "Donor age must be between 18 and 65.");
            return;
        }
        if (!Validator.isValidContact(contact)) {
            MessageBox.showWarning(this, "Contact number must be 11 digits and start with 01.");
            return;
        }

        String sql = "INSERT INTO donors (name, age, contact, blood_group, city, availability) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, contact);
            ps.setString(4, bloodGroup);
            ps.setString(5, city);
            ps.setString(6, availability);
            ps.executeUpdate();

            int newId = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    newId = keys.getInt(1);
                }
            }

            MessageBox.showInfo(this, "Donor saved successfully.\nDonor ID: " + newId);
            clearForm();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        contactField.setText("");
        cityField.setText("");
        bloodGroupBox.setSelectedIndex(0);
        availabilityBox.setSelectedIndex(0);
        nameField.requestFocus();
    }
}
