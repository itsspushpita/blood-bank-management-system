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
 * Screen for adding units to the blood stock.
 */
public class StockIncreasePanel extends BasePanel {

    private JComboBox<String> bloodGroupBox;
    private JLabel currentUnitsLabel;
    private JTextField unitsField;
    private JButton backButton;
    private JButton increaseButton;

    public StockIncreasePanel() {
        super("Stock Increase", "Add blood units to the stock", MENU_STOCK);

        bloodGroupBox = UIStyle.createComboBox(StockHelper.BLOOD_GROUPS);
        bloodGroupBox.addActionListener(this);

        currentUnitsLabel = UIStyle.createValueLabel();
        unitsField = UIStyle.createTextField();

        JPanel form = UIStyle.createFormPanel();
        UIStyle.addFormRow(form, "Blood Group", bloodGroupBox);
        UIStyle.addFormRow(form, "Current Units", currentUnitsLabel);
        UIStyle.addFormRow(form, "Units to Add", unitsField);

        increaseButton = UIStyle.createPrimaryButton("Increase Stock");
        increaseButton.addActionListener(this);

        backButton = UIStyle.createSecondaryButton("Back to Stock Details");
        backButton.addActionListener(this);

        JPanel card = UIStyle.createCard("Increase Stock",
                "Choose a blood group and enter how many units were received.");
        card.setPreferredSize(new Dimension(520, 330));
        card.add(form, BorderLayout.CENTER);
        card.add(UIStyle.createButtonRow(backButton, increaseButton), BorderLayout.SOUTH);

        showInCenter(card);
        showCurrentUnits();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backButton) {
            openScreen(new StockDetailsPanel());
        } else if (e.getSource() == bloodGroupBox) {
            showCurrentUnits();
        } else if (e.getSource() == increaseButton) {
            increaseStock();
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

    private void increaseStock() {
        String unitsText = unitsField.getText().trim();
        if (!Validator.isNumber(unitsText) || Integer.parseInt(unitsText) <= 0) {
            MessageBox.showWarning(this, "Please enter a valid number of units (more than 0).");
            return;
        }

        int units = Integer.parseInt(unitsText);
        String group = (String) bloodGroupBox.getSelectedItem();
        String sql = "UPDATE blood_stock SET units_available = units_available + ? WHERE blood_group = ?";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, units);
            ps.setString(2, group);
            ps.executeUpdate();

            MessageBox.showInfo(this, units + " unit(s) added to " + group + ".");
            unitsField.setText("");
            showCurrentUnits();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }
}
