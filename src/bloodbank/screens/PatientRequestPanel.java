package bloodbank.screens;

import bloodbank.database.ConnectionProvider;
import bloodbank.database.StockHelper;
import bloodbank.util.MessageBox;
import bloodbank.util.StatusCellRenderer;
import bloodbank.util.UIStyle;
import bloodbank.util.Validator;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Screen for recording patient blood requests and approving or rejecting them.
 */
public class PatientRequestPanel extends BasePanel {

    private JTextField patientNameField;
    private JTextField contactField;
    private JComboBox<String> bloodGroupBox;
    private JTextField unitsField;
    private JTextField hospitalField;
    private JButton submitButton;

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton approveButton;
    private JButton rejectButton;

    public PatientRequestPanel() {
        super("Patient Blood Requests", "Record new requests and update their status", MENU_REQUESTS);

        body.add(createFormCard(), BorderLayout.NORTH);
        body.add(createListCard(), BorderLayout.CENTER);

        loadRequests();
    }

    /** Creates the request form with labels above the input fields. */
    private JPanel createFormCard() {
        patientNameField = UIStyle.createTextField();
        contactField = UIStyle.createTextField();
        bloodGroupBox = UIStyle.createComboBox(StockHelper.BLOOD_GROUPS);
        unitsField = UIStyle.createTextField();
        hospitalField = UIStyle.createTextField();

        submitButton = UIStyle.createPrimaryButton("Submit");
        submitButton.addActionListener(this);

        JPanel form = new JPanel(new GridLayout(2, 6, 12, 6));
        form.setBackground(UIStyle.WHITE);

        form.add(UIStyle.createLabel("Patient Name"));
        form.add(UIStyle.createLabel("Contact"));
        form.add(UIStyle.createLabel("Blood Group"));
        form.add(UIStyle.createLabel("Units Required"));
        form.add(UIStyle.createLabel("Hospital / Location"));
        form.add(new JLabel(""));

        form.add(patientNameField);
        form.add(contactField);
        form.add(bloodGroupBox);
        form.add(unitsField);
        form.add(hospitalField);
        form.add(submitButton);

        JPanel card = UIStyle.createCard("New Request", "Fill in the patient's details and click Submit.");
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel createListCard() {
        tableModel = UIStyle.createTableModel(new String[]{
            "ID", "Patient", "Blood Group", "Units", "Hospital / Location", "Date", "Status"});
        table = UIStyle.createTable(tableModel);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());
        UIStyle.setColumnWidth(table, 0, 40);
        UIStyle.setColumnWidth(table, 1, 140);
        UIStyle.setColumnWidth(table, 2, 90);
        UIStyle.setColumnWidth(table, 3, 50);
        UIStyle.setColumnWidth(table, 4, 230);
        UIStyle.setColumnWidth(table, 5, 100);
        UIStyle.setColumnWidth(table, 6, 90);

        approveButton = UIStyle.createSuccessButton("Approve Selected");
        rejectButton = UIStyle.createSecondaryButton("Reject Selected");
        approveButton.addActionListener(this);
        rejectButton.addActionListener(this);

        JPanel card = UIStyle.createCard("All Requests",
                "Select a pending request, then click Approve or Reject.");
        card.add(UIStyle.createScrollPane(table), BorderLayout.CENTER);
        card.add(UIStyle.createButtonRow(rejectButton, approveButton), BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submitButton) {
            submitRequest();
        } else if (e.getSource() == approveButton) {
            approveRequest();
        } else if (e.getSource() == rejectButton) {
            rejectRequest();
        }
    }

    /** Saves a new request with the status "Pending". */
    private void submitRequest() {
        String patientName = patientNameField.getText().trim();
        String contact = contactField.getText().trim();
        String unitsText = unitsField.getText().trim();
        String hospital = hospitalField.getText().trim();
        String group = (String) bloodGroupBox.getSelectedItem();

        if (Validator.isEmpty(patientName) || Validator.isEmpty(contact)
                || Validator.isEmpty(unitsText) || Validator.isEmpty(hospital)) {
            MessageBox.showWarning(this, "Please fill in all the fields.");
            return;
        }
        if (!Validator.isValidContact(contact)) {
            MessageBox.showWarning(this, "Contact number must be 11 digits and start with 01.");
            return;
        }
        if (!Validator.isNumber(unitsText) || Integer.parseInt(unitsText) <= 0) {
            MessageBox.showWarning(this, "Units required must be a number greater than 0.");
            return;
        }

        String sql = "INSERT INTO blood_requests (stock_id, patient_name, contact, units_required, "
                + "hospital_location, request_date, status) VALUES (?, ?, ?, ?, ?, ?, 'Pending')";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, StockHelper.getStockId(group));
            ps.setString(2, patientName);
            ps.setString(3, contact);
            ps.setInt(4, Integer.parseInt(unitsText));
            ps.setString(5, hospital);
            ps.setDate(6, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();

            MessageBox.showInfo(this, "Request submitted. Status: Pending.");
            clearForm();
            loadRequests();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    /** Approves the selected request and removes the units from the stock. */
    private void approveRequest() {
        int row = getSelectedPendingRow();
        if (row == -1) {
            return;
        }

        int requestId = (Integer) tableModel.getValueAt(row, 0);
        String group = (String) tableModel.getValueAt(row, 2);
        int units = (Integer) tableModel.getValueAt(row, 3);

        try {
            int available = StockHelper.getUnits(group);
            if (units > available) {
                MessageBox.showWarning(this, "Not enough " + group + " blood in stock.\n"
                        + "Required: " + units + " unit(s), Available: " + available + " unit(s).");
                return;
            }

            try (Connection con = ConnectionProvider.getConnection()) {
                PreparedStatement stock = con.prepareStatement(
                        "UPDATE blood_stock SET units_available = units_available - ? WHERE blood_group = ?");
                stock.setInt(1, units);
                stock.setString(2, group);
                stock.executeUpdate();
                stock.close();

                PreparedStatement status = con.prepareStatement(
                        "UPDATE blood_requests SET status = 'Approved' WHERE request_id = ?");
                status.setInt(1, requestId);
                status.executeUpdate();
                status.close();
            }

            MessageBox.showInfo(this, "Request approved. " + units + " unit(s) of " + group
                    + " removed from stock.");
            loadRequests();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    /** Marks the selected request as Rejected. */
    private void rejectRequest() {
        int row = getSelectedPendingRow();
        if (row == -1) {
            return;
        }
        if (!MessageBox.confirm(this, "Do you want to reject this request?")) {
            return;
        }

        int requestId = (Integer) tableModel.getValueAt(row, 0);
        String sql = "UPDATE blood_requests SET status = 'Rejected' WHERE request_id = ?";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, requestId);
            ps.executeUpdate();
            MessageBox.showInfo(this, "Request rejected.");
            loadRequests();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    /** Returns the selected row if it is a pending request; otherwise shows a message and returns -1. */
    private int getSelectedPendingRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            MessageBox.showWarning(this, "Please select a request from the table first.");
            return -1;
        }
        String status = (String) tableModel.getValueAt(row, 6);
        if (!status.equals("Pending")) {
            MessageBox.showWarning(this, "This request is already " + status + ".");
            return -1;
        }
        return row;
    }

    /** Loads all requests, joined with blood_stock to show the blood group. */
    private void loadRequests() {
        String sql = "SELECT r.request_id, r.patient_name, s.blood_group, r.units_required, "
                + "r.hospital_location, r.request_date, r.status "
                + "FROM blood_requests r JOIN blood_stock s ON r.stock_id = s.stock_id "
                + "ORDER BY r.request_id DESC";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("request_id"),
                    rs.getString("patient_name"),
                    rs.getString("blood_group"),
                    rs.getInt("units_required"),
                    rs.getString("hospital_location"),
                    rs.getDate("request_date"),
                    rs.getString("status")
                });
            }

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    private void clearForm() {
        patientNameField.setText("");
        contactField.setText("");
        unitsField.setText("");
        hospitalField.setText("");
        bloodGroupBox.setSelectedIndex(0);
    }
}
