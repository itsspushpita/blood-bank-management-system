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
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Screen for recording donations. Each donation increases the stock of the donor's blood group.
 */
public class DonationPanel extends BasePanel {

    private JTextField donorIdField;
    private JButton findButton;
    private JLabel donorNameValue;
    private JLabel bloodGroupValue;
    private JLabel availabilityValue;
    private JComboBox<String> unitsBox;
    private JTextField dateField;
    private JButton saveButton;
    private DefaultTableModel tableModel;

    private int loadedDonorId = -1;
    private String loadedBloodGroup = "";

    public DonationPanel() {
        super("Donation Records", "Record a new donation and view donation history", MENU_DONATIONS);
        body.setLayout(new BorderLayout(20, 0));

        body.add(createFormCard(), BorderLayout.WEST);
        body.add(createHistoryCard(), BorderLayout.CENTER);

        loadDonations();
    }

    private JPanel createFormCard() {
        donorIdField = UIStyle.createTextField();
        donorIdField.setColumns(6);
        findButton = UIStyle.createSecondaryButton("Find");
        findButton.addActionListener(this);

        JPanel idRow = new JPanel(new BorderLayout(8, 0));
        idRow.setOpaque(false);
        idRow.add(donorIdField, BorderLayout.CENTER);
        idRow.add(findButton, BorderLayout.EAST);

        donorNameValue = UIStyle.createValueLabel();
        bloodGroupValue = UIStyle.createValueLabel();
        availabilityValue = UIStyle.createValueLabel();
        unitsBox = UIStyle.createComboBox(new String[]{"1", "2"});
        dateField = UIStyle.createTextField();
        dateField.setText(LocalDate.now().toString());

        JPanel form = UIStyle.createFormPanel();
        UIStyle.addFormRow(form, "Donor ID", idRow);
        UIStyle.addFormRow(form, "Donor Name", donorNameValue);
        UIStyle.addFormRow(form, "Blood Group", bloodGroupValue);
        UIStyle.addFormRow(form, "Availability", availabilityValue);
        UIStyle.addFormRow(form, "Units", unitsBox);
        UIStyle.addFormRow(form, "Date", dateField);

        saveButton = UIStyle.createPrimaryButton("Save Donation");
        saveButton.setEnabled(false);
        saveButton.addActionListener(this);

        JPanel card = UIStyle.createCard("New Donation", "Date format: YYYY-MM-DD");
        card.setPreferredSize(new Dimension(340, 0));
        card.add(UIStyle.keepAtTop(form), BorderLayout.CENTER);
        card.add(UIStyle.createButtonRow(saveButton), BorderLayout.SOUTH);
        return card;
    }

    private JPanel createHistoryCard() {
        tableModel = UIStyle.createTableModel(
                new String[]{"ID", "Donor Name", "Blood Group", "Units", "Date"});
        JTable table = UIStyle.createTable(tableModel);
        UIStyle.setColumnWidth(table, 0, 40);
        UIStyle.setColumnWidth(table, 1, 160);
        UIStyle.setColumnWidth(table, 2, 90);
        UIStyle.setColumnWidth(table, 3, 50);
        UIStyle.setColumnWidth(table, 4, 100);

        JPanel card = UIStyle.createCard("Donation History", "Most recent donations are shown first.");
        card.add(UIStyle.createScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == findButton) {
            findDonor();
        } else if (e.getSource() == saveButton) {
            saveDonation();
        }
    }

    /** Loads the donor details for the entered ID. */
    private void findDonor() {
        String idText = donorIdField.getText().trim();
        if (!Validator.isNumber(idText)) {
            MessageBox.showWarning(this, "Please enter a valid Donor ID (a number).");
            return;
        }

        String sql = "SELECT donor_id, name, blood_group, availability FROM donors WHERE donor_id = ?";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(idText));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    loadedDonorId = rs.getInt("donor_id");
                    loadedBloodGroup = rs.getString("blood_group");
                    donorNameValue.setText(rs.getString("name"));
                    bloodGroupValue.setText(loadedBloodGroup);
                    availabilityValue.setText(rs.getString("availability"));
                    saveButton.setEnabled(true);
                } else {
                    MessageBox.showWarning(this, "No donor found with ID " + idText + ".");
                    clearForm();
                }
            }

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    /** Saves the donation and adds the units to the stock. */
    private void saveDonation() {
        if (availabilityValue.getText().equals("Not Available")) {
            MessageBox.showWarning(this, "This donor is marked as 'Not Available' and cannot donate now.");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException ex) {
            MessageBox.showWarning(this, "Please enter the date in YYYY-MM-DD format, for example 2026-12-02.");
            return;
        }
        if (date.isAfter(LocalDate.now())) {
            MessageBox.showWarning(this, "The donation date cannot be in the future.");
            return;
        }

        int units = Integer.parseInt((String) unitsBox.getSelectedItem());

        try (Connection con = ConnectionProvider.getConnection()) {
            int stockId = StockHelper.getStockId(loadedBloodGroup);

            PreparedStatement insert = con.prepareStatement(
                    "INSERT INTO donations (donor_id, stock_id, units, donation_date) VALUES (?, ?, ?, ?)");
            insert.setInt(1, loadedDonorId);
            insert.setInt(2, stockId);
            insert.setInt(3, units);
            insert.setDate(4, Date.valueOf(date));
            insert.executeUpdate();
            insert.close();

            PreparedStatement update = con.prepareStatement(
                    "UPDATE blood_stock SET units_available = units_available + ? WHERE stock_id = ?");
            update.setInt(1, units);
            update.setInt(2, stockId);
            update.executeUpdate();
            update.close();

            MessageBox.showInfo(this, "Donation saved.\n" + units + " unit(s) added to "
                    + loadedBloodGroup + " stock.");
            clearForm();
            loadDonations();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    /** Loads all donations, joined with donors and blood_stock. */
    private void loadDonations() {
        String sql = "SELECT d.donation_id, dn.name, s.blood_group, d.units, d.donation_date "
                + "FROM donations d "
                + "JOIN donors dn ON d.donor_id = dn.donor_id "
                + "JOIN blood_stock s ON d.stock_id = s.stock_id "
                + "ORDER BY d.donation_date DESC, d.donation_id DESC";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("donation_id"),
                    rs.getString("name"),
                    rs.getString("blood_group"),
                    rs.getInt("units"),
                    rs.getDate("donation_date")
                });
            }

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    private void clearForm() {
        loadedDonorId = -1;
        loadedBloodGroup = "";
        donorIdField.setText("");
        donorNameValue.setText("-");
        bloodGroupValue.setText("-");
        availabilityValue.setText("-");
        unitsBox.setSelectedIndex(0);
        dateField.setText(LocalDate.now().toString());
        saveButton.setEnabled(false);
    }
}
