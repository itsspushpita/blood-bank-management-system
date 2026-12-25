package bloodbank.screens;

import bloodbank.database.ConnectionProvider;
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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Screen for deleting a donor record.
 */
public class DeleteDonorPanel extends BasePanel {

    private JTextField idField;
    private JButton backButton;
    private JButton searchButton;
    private JButton deleteButton;

    private JLabel nameValue;
    private JLabel ageValue;
    private JLabel contactValue;
    private JLabel bloodGroupValue;
    private JLabel cityValue;
    private JLabel availabilityValue;

    private int loadedDonorId = -1;

    public DeleteDonorPanel() {
        super("Delete Donor", "Remove a donor record from the system", MENU_DONORS);

        idField = UIStyle.createTextField();
        searchButton = UIStyle.createSecondaryButton("Search");
        searchButton.addActionListener(this);

        JPanel idRow = new JPanel(new BorderLayout(10, 0));
        idRow.setOpaque(false);
        idRow.add(idField, BorderLayout.CENTER);
        idRow.add(searchButton, BorderLayout.EAST);

        nameValue = UIStyle.createValueLabel();
        ageValue = UIStyle.createValueLabel();
        contactValue = UIStyle.createValueLabel();
        bloodGroupValue = UIStyle.createValueLabel();
        cityValue = UIStyle.createValueLabel();
        availabilityValue = UIStyle.createValueLabel();

        JPanel form = UIStyle.createFormPanel();
        UIStyle.addFormRow(form, "Donor ID", idRow);
        UIStyle.addFormRow(form, "Full Name", nameValue);
        UIStyle.addFormRow(form, "Age", ageValue);
        UIStyle.addFormRow(form, "Contact Number", contactValue);
        UIStyle.addFormRow(form, "Blood Group", bloodGroupValue);
        UIStyle.addFormRow(form, "City / Location", cityValue);
        UIStyle.addFormRow(form, "Availability", availabilityValue);

        deleteButton = UIStyle.createPrimaryButton("Delete Donor");
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(this);

        backButton = UIStyle.createSecondaryButton("Back to Donor List");
        backButton.addActionListener(this);

        JPanel card = UIStyle.createCard("Find Donor",
                "Enter the Donor ID and click Search. Check the details before deleting.");
        card.setPreferredSize(new Dimension(580, 520));
        card.add(form, BorderLayout.CENTER);
        card.add(UIStyle.createButtonRow(backButton, deleteButton), BorderLayout.SOUTH);

        showInCenter(card);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backButton) {
            openScreen(new AllDonorsPanel());
        } else if (e.getSource() == searchButton) {
            searchDonor();
        } else if (e.getSource() == deleteButton) {
            deleteDonor();
        }
    }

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
                    nameValue.setText(rs.getString("name"));
                    ageValue.setText(String.valueOf(rs.getInt("age")));
                    contactValue.setText(rs.getString("contact"));
                    bloodGroupValue.setText(rs.getString("blood_group"));
                    cityValue.setText(rs.getString("city"));
                    availabilityValue.setText(rs.getString("availability"));
                    deleteButton.setEnabled(true);
                } else {
                    MessageBox.showWarning(this, "No donor found with ID " + idText + ".");
                    clearDetails();
                }
            }

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    private void deleteDonor() {
        boolean yes = MessageBox.confirm(this,
                "Are you sure you want to delete " + nameValue.getText() + "?\nThis cannot be undone.");
        if (!yes) {
            return;
        }

        try (Connection con = ConnectionProvider.getConnection()) {

            // A donor with donation records cannot be deleted (foreign key constraint).
            PreparedStatement check = con.prepareStatement(
                    "SELECT COUNT(*) FROM donations WHERE donor_id = ?");
            check.setInt(1, loadedDonorId);
            ResultSet rs = check.executeQuery();
            rs.next();
            int donationCount = rs.getInt(1);
            rs.close();
            check.close();

            if (donationCount > 0) {
                MessageBox.showWarning(this, "This donor has " + donationCount
                        + " donation record(s), so the donor cannot be deleted.\n"
                        + "You can mark the donor as 'Not Available' from Update Donor instead.");
                return;
            }

            PreparedStatement delete = con.prepareStatement("DELETE FROM donors WHERE donor_id = ?");
            delete.setInt(1, loadedDonorId);
            delete.executeUpdate();
            delete.close();

            MessageBox.showInfo(this, "Donor deleted successfully.");
            idField.setText("");
            clearDetails();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    private void clearDetails() {
        loadedDonorId = -1;
        nameValue.setText("-");
        ageValue.setText("-");
        contactValue.setText("-");
        bloodGroupValue.setText("-");
        cityValue.setText("-");
        availabilityValue.setText("-");
        deleteButton.setEnabled(false);
    }
}
