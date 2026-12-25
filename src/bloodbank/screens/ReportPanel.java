package bloodbank.screens;

import bloodbank.database.ConnectionProvider;
import bloodbank.database.StockHelper;
import bloodbank.util.MessageBox;
import bloodbank.util.StatusCellRenderer;
import bloodbank.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Screen that shows summary reports of donors, stock, donations and requests.
 */
public class ReportPanel extends BasePanel {

    private JPanel summaryPanel;
    private DefaultTableModel tableModel;
    private JButton refreshButton;

    public ReportPanel() {
        super("Reports", "Summary of donors, stock, donations and requests", MENU_REPORTS);

        summaryPanel = new JPanel(new GridLayout(2, 4, 12, 12));
        summaryPanel.setOpaque(false);

        tableModel = UIStyle.createTableModel(new String[]{
            "Blood Group", "Units in Stock", "Registered Donors", "Units Donated", "Requests", "Stock Status"});
        JTable table = UIStyle.createTable(tableModel);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        refreshButton = UIStyle.createSecondaryButton("Refresh");
        refreshButton.addActionListener(this);

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        tableTop.add(UIStyle.createHeading("Blood Group Summary"), BorderLayout.WEST);
        tableTop.add(refreshButton, BorderLayout.EAST);

        JPanel tableSection = new JPanel(new BorderLayout(0, 10));
        tableSection.setOpaque(false);
        tableSection.add(tableTop, BorderLayout.NORTH);
        tableSection.add(UIStyle.createScrollPane(table), BorderLayout.CENTER);

        body.add(summaryPanel, BorderLayout.NORTH);
        body.add(tableSection, BorderLayout.CENTER);

        loadReport();
    }

    private void loadReport() {
        try {
            summaryPanel.removeAll();
            summaryPanel.add(createSummaryCard("Total Donors",
                    countValue("SELECT COUNT(*) FROM donors"), UIStyle.PRIMARY));
            summaryPanel.add(createSummaryCard("Available Donors",
                    countValue("SELECT COUNT(*) FROM donors WHERE availability = 'Available'"), UIStyle.SUCCESS));
            summaryPanel.add(createSummaryCard("Total Units in Stock",
                    countValue("SELECT IFNULL(SUM(units_available), 0) FROM blood_stock"), UIStyle.PRIMARY));
            summaryPanel.add(createSummaryCard("Total Donations",
                    countValue("SELECT COUNT(*) FROM donations"), UIStyle.PRIMARY));
            summaryPanel.add(createSummaryCard("Total Requests",
                    countValue("SELECT COUNT(*) FROM blood_requests"), UIStyle.PRIMARY));
            summaryPanel.add(createSummaryCard("Pending Requests",
                    countValue("SELECT COUNT(*) FROM blood_requests WHERE status = 'Pending'"), UIStyle.WARNING));
            summaryPanel.add(createSummaryCard("Approved Requests",
                    countValue("SELECT COUNT(*) FROM blood_requests WHERE status = 'Approved'"), UIStyle.SUCCESS));
            summaryPanel.add(createSummaryCard("Rejected Requests",
                    countValue("SELECT COUNT(*) FROM blood_requests WHERE status = 'Rejected'"), UIStyle.DANGER));
            summaryPanel.revalidate();
            summaryPanel.repaint();

            HashMap<String, Integer> stock = StockHelper.getStockMap();
            HashMap<String, Integer> donors = loadCountMap(
                    "SELECT blood_group, COUNT(*) FROM donors GROUP BY blood_group");
            HashMap<String, Integer> donated = loadCountMap(
                    "SELECT s.blood_group, SUM(d.units) FROM donations d "
                    + "JOIN blood_stock s ON d.stock_id = s.stock_id GROUP BY s.blood_group");
            HashMap<String, Integer> requests = loadCountMap(
                    "SELECT s.blood_group, COUNT(*) FROM blood_requests r "
                    + "JOIN blood_stock s ON r.stock_id = s.stock_id GROUP BY s.blood_group");

            tableModel.setRowCount(0);
            for (String group : StockHelper.BLOOD_GROUPS) {
                int units = getValue(stock, group);
                String status = StockHelper.isLow(units) ? "Low" : "OK";

                tableModel.addRow(new Object[]{
                    group,
                    units,
                    getValue(donors, group),
                    getValue(donated, group),
                    getValue(requests, group),
                    status
                });
            }

        } catch (SQLException e) {
            MessageBox.showDatabaseError(this, e);
        }
    }

    /** Runs a query that returns a single number. */
    private int countValue(String sql) throws SQLException {
        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /** Runs a GROUP BY query and returns the results as blood group to count pairs. */
    private HashMap<String, Integer> loadCountMap(String sql) throws SQLException {
        HashMap<String, Integer> map = new HashMap<String, Integer>();

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                map.put(rs.getString(1), rs.getInt(2));
            }
        }
        return map;
    }

    /** Returns the value for a key, or 0 if the key is not present. */
    private int getValue(HashMap<String, Integer> map, String key) {
        if (map.containsKey(key)) {
            return map.get(key);
        }
        return 0;
    }

    /** Creates a summary card with a value and a title. */
    private JPanel createSummaryCard(String title, int value, Color color) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(UIStyle.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));

        JLabel valueLabel = new JLabel(String.valueOf(value));
        valueLabel.setFont(new Font(UIStyle.FONT_NAME, Font.BOLD, 28));
        valueLabel.setForeground(color);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(UIStyle.createMutedLabel(title), BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == refreshButton) {
            loadReport();
        }
    }
}
