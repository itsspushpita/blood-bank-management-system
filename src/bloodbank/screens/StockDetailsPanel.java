package bloodbank.screens;

import bloodbank.database.StockHelper;
import bloodbank.util.MessageBox;
import bloodbank.util.StatusCellRenderer;
import bloodbank.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.HashMap;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Screen that shows the available units of each blood group.
 */
public class StockDetailsPanel extends BasePanel {

    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private JLabel lowLabel;

    private JButton increaseButton;
    private JButton decreaseButton;
    private JButton refreshButton;

    public StockDetailsPanel() {
        super("Stock Details", "Available units of every blood group", MENU_STOCK);

        totalLabel = UIStyle.createHeading("Total units: 0");
        lowLabel = UIStyle.createMutedLabel("");

        increaseButton = UIStyle.createPrimaryButton("+ Increase Stock");
        decreaseButton = UIStyle.createSecondaryButton("- Decrease Stock");
        refreshButton = UIStyle.createSecondaryButton("Refresh");

        JPanel textPanel = new JPanel(new BorderLayout(0, 4));
        textPanel.setOpaque(false);
        textPanel.add(totalLabel, BorderLayout.NORTH);
        textPanel.add(lowLabel, BorderLayout.SOUTH);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.add(textPanel, BorderLayout.WEST);
        topBar.add(createActionBar(refreshButton, decreaseButton, increaseButton), BorderLayout.EAST);

        tableModel = UIStyle.createTableModel(new String[]{"Blood Group", "Units Available", "Status"});
        JTable table = UIStyle.createTable(tableModel);
        table.setRowHeight(42);
        table.getColumnModel().getColumn(2).setCellRenderer(new StatusCellRenderer());

        body.add(topBar, BorderLayout.NORTH);
        body.add(UIStyle.createScrollPane(table), BorderLayout.CENTER);

        loadStock();
    }

    private void loadStock() {
        try {
            HashMap<String, Integer> stock = StockHelper.getStockMap();
            tableModel.setRowCount(0);

            int total = 0;
            int lowCount = 0;

            for (String group : StockHelper.BLOOD_GROUPS) {
                int units = 0;
                if (stock.containsKey(group)) {
                    units = stock.get(group);
                }

                String status = "OK";
                if (StockHelper.isLow(units)) {
                    status = "Low";
                    lowCount++;
                }

                tableModel.addRow(new Object[]{group, units, status});
                total = total + units;
            }

            totalLabel.setText("Total units: " + total);
            lowLabel.setText(lowCount + " blood group(s) are low. A group is low when it has less than "
                    + StockHelper.LOW_STOCK_LIMIT + " units.");

        } catch (SQLException e) {
            MessageBox.showDatabaseError(this, e);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == increaseButton) {
            openScreen(new StockIncreasePanel());
        } else if (e.getSource() == decreaseButton) {
            openScreen(new StockDecreasePanel());
        } else if (e.getSource() == refreshButton) {
            loadStock();
        }
    }
}
