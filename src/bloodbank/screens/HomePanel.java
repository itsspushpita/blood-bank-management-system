package bloodbank.screens;

import bloodbank.database.ConnectionProvider;
import bloodbank.database.StockHelper;
import bloodbank.util.MessageBox;
import bloodbank.util.Session;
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

/**
 * Dashboard showing blood stock, low stock alerts, summary figures and quick actions.
 */
public class HomePanel extends BasePanel {

    private JButton addDonorButton;
    private JButton donationButton;
    private JButton requestButton;
    private JButton searchButton;

    public HomePanel() {
        super("Dashboard", "Welcome, " + Session.getUsername() + ". Here is today's blood bank overview.",
                MENU_DASHBOARD);

        JPanel bottom = new JPanel(new BorderLayout(0, 20));
        bottom.setOpaque(false);
        bottom.add(createSummarySection(), BorderLayout.NORTH);
        bottom.add(createQuickActions(), BorderLayout.CENTER);

        body.add(createStockSection(), BorderLayout.NORTH);
        body.add(bottom, BorderLayout.CENTER);
    }

    private JPanel createStockSection() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);
        section.add(UIStyle.createHeading("Blood Stock Overview"), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 4, 12, 12));
        cards.setOpaque(false);

        try {
            HashMap<String, Integer> stock = StockHelper.getStockMap();
            String lowGroups = "";

            for (String group : StockHelper.BLOOD_GROUPS) {
                int units = 0;
                if (stock.containsKey(group)) {
                    units = stock.get(group);
                }
                cards.add(createStockCard(group, units));

                if (StockHelper.isLow(units)) {
                    lowGroups = lowGroups + group + "  ";
                }
            }
            section.add(cards, BorderLayout.CENTER);

            if (!lowGroups.isEmpty()) {
                section.add(createWarningBar(lowGroups.trim()), BorderLayout.SOUTH);
            }

        } catch (SQLException e) {
            MessageBox.showDatabaseError(this, e);
        }
        return section;
    }

    /** Creates a stock card for one blood group. */
    private JPanel createStockCard(String group, int units) {
        boolean low = StockHelper.isLow(units);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(low ? new Color(255, 245, 245) : UIStyle.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(low ? new Color(243, 185, 185) : UIStyle.BORDER),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));

        JLabel groupLabel = new JLabel(group);
        groupLabel.setFont(new Font(UIStyle.FONT_NAME, Font.BOLD, 26));
        groupLabel.setForeground(UIStyle.PRIMARY);

        JLabel unitsLabel = new JLabel(units + " units");
        unitsLabel.setFont(UIStyle.BOLD_FONT);
        unitsLabel.setForeground(UIStyle.TEXT);

        JLabel statusLabel = new JLabel(low ? "Low stock" : "Available");
        statusLabel.setFont(UIStyle.SMALL_FONT);
        statusLabel.setForeground(low ? UIStyle.DANGER : UIStyle.SUCCESS);

        JPanel right = new JPanel(new GridLayout(2, 1));
        right.setOpaque(false);
        right.add(unitsLabel);
        right.add(statusLabel);

        card.add(groupLabel, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private JPanel createWarningBar(String lowGroups) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UIStyle.PRIMARY_LIGHT);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel text = new JLabel("Low stock alert:  " + lowGroups
                + "   (less than " + StockHelper.LOW_STOCK_LIMIT + " units available)");
        text.setFont(UIStyle.BOLD_FONT);
        text.setForeground(UIStyle.PRIMARY_DARK);
        bar.add(text, BorderLayout.CENTER);
        return bar;
    }

    private JPanel createSummarySection() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);

        try {
            row.add(createSummaryCard("Total Donors",
                    countValue("SELECT COUNT(*) FROM donors"), UIStyle.TEXT));
            row.add(createSummaryCard("Total Units in Stock",
                    countValue("SELECT IFNULL(SUM(units_available), 0) FROM blood_stock"), UIStyle.TEXT));
            row.add(createSummaryCard("Pending Requests",
                    countValue("SELECT COUNT(*) FROM blood_requests WHERE status = 'Pending'"), UIStyle.WARNING));
            row.add(createSummaryCard("Total Donations",
                    countValue("SELECT COUNT(*) FROM donations"), UIStyle.TEXT));
        } catch (SQLException e) {
            MessageBox.showDatabaseError(this, e);
        }
        return row;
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

    private JPanel createSummaryCard(String title, int value, Color color) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(UIStyle.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        JLabel valueLabel = new JLabel(String.valueOf(value));
        valueLabel.setFont(new Font(UIStyle.FONT_NAME, Font.BOLD, 26));
        valueLabel.setForeground(color);

        card.add(UIStyle.createMutedLabel(title), BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createQuickActions() {
        addDonorButton = UIStyle.createMenuButton("+  Add New Donor");
        donationButton = UIStyle.createMenuButton("+  Record Donation");
        requestButton = UIStyle.createMenuButton("+  New Patient Request");
        searchButton = UIStyle.createMenuButton("Search Donor");

        addDonorButton.addActionListener(this);
        donationButton.addActionListener(this);
        requestButton.addActionListener(this);
        searchButton.addActionListener(this);

        JPanel buttons = new JPanel(new GridLayout(1, 4, 12, 0));
        buttons.setBackground(UIStyle.WHITE);
        buttons.add(addDonorButton);
        buttons.add(donationButton);
        buttons.add(requestButton);
        buttons.add(searchButton);

        JPanel card = UIStyle.createCard("Quick Actions", "Shortcuts to the most used tasks.");
        card.add(buttons, BorderLayout.CENTER);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(card, BorderLayout.NORTH);
        return holder;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addDonorButton) {
            openScreen(new AddDonorPanel());
        } else if (e.getSource() == donationButton) {
            openScreen(new DonationPanel());
        } else if (e.getSource() == requestButton) {
            openScreen(new PatientRequestPanel());
        } else if (e.getSource() == searchButton) {
            openScreen(new SearchByBloodGroupPanel());
        }
    }
}
