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
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Screen for removing units from the blood stock.
 */
public class StockDecreasePanel extends BasePanel {

    private JComboBox<String> bloodGroupBox;
    private JLabel currentUnitsLabel;
    private JTextField unitsField;
    private JButton backButton;
    private JButton decreaseButton;

    public StockDecreasePanel() {
        super("Stock Decrease", "Remove blood units from the stock", MENU_STOCK);

        bloodGroupBox = UIStyle.createComboBox(StockHelper.BLOOD_GROUPS);
        bloodGroupBox.addActionListener(this);

        currentUnitsLabel = UIStyle.createValueLabel();
        unitsField = UIStyle.createTextField();

        JPanel form = UIStyle.createFormPanel();
        UIStyle.addFormRow(form, "Blood Group", bloodGroupBox);
        UIStyle.addFormRow(form, "Current Units", currentUnitsLabel);
        UIStyle.addFormRow(form, "Units to Remove", unitsField);

        decreaseButton = UIStyle.createPrimaryButton("Decrease Stock");
        decreaseButton.addActionListener(this);

        backButton = UIStyle.createSecondaryButton("Back to Stock Details");
        backButton.addActionListener(this);

        JPanel card = UIStyle.createCard("Decrease Stock",
                "Choose a blood group and enter how many units were issued.");
        card.setPreferredSize(new Dimension(520, 330));
        card.add(form, BorderLayout.CENTER);
        card.add(UIStyle.createButtonRow(backButton, decreaseButton), BorderLayout.SOUTH);

        showInCenter(card);
        showCurrentUnits();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backButton) {
            openScreen(new StockDetailsPanel());
        } else if (e.getSource() == bloodGroupBox) {
            showCurrentUnits();
        } else if (e.getSource() == decreaseButton) {
            decreaseStock();
        }
    }

    private void showCurrentUnits() {
        try {
            String group = (String) bloodGroupBox.getSelectedItem();
            currentUnitsLabel.setText(StockHelper.getUnits(group) + " units");
        } catch (SQLException e) {
            MessageBox.showDatabaseError(this, e);
        }
    }

    private void decreaseStock() {
        String unitsText = unitsField.getText().trim();
        if (!Validator.isNumber(unitsText) || Integer.parseInt(unitsText) <= 0) {
            MessageBox.showWarning(this, "Please enter a valid number of units (more than 0).");
            return;
        }

        int units = Integer.parseInt(unitsText);
        String group = (String) bloodGroupBox.getSelectedItem();

        try {
            int available = StockHelper.getUnits(group);
            if (units > available) {
                MessageBox.showWarning(this, "Only " + available + " unit(s) of " + group
                        + " are available. You cannot remove " + units + ".");
                return;
            }

            String sql = "UPDATE blood_stock SET units_available = units_available - ? WHERE blood_group = ?";

            try (Connection con = ConnectionProvider.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, units);
                ps.setString(2, group);
                ps.executeUpdate();
            }

            int left = available - units;
            String message = units + " unit(s) removed from " + group + ".";
            if (StockHelper.isLow(left)) {
                message = message + "\n\nWarning: " + group + " is now LOW (" + left + " units left).";
            }
            MessageBox.showInfo(this, message);
            unitsField.setText("");
            showCurrentUnits();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }
}
