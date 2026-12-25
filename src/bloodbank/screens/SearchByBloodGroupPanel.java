package bloodbank.screens;

import bloodbank.database.DonorSearch;
import bloodbank.database.StockHelper;
import bloodbank.model.Donor;
import bloodbank.util.MessageBox;
import bloodbank.util.StatusCellRenderer;
import bloodbank.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Screen for searching donors by blood group.
 */
public class SearchByBloodGroupPanel extends BasePanel {

    private JComboBox<String> bloodGroupBox;
    private JButton searchButton;
    private JButton switchButton;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;

    public SearchByBloodGroupPanel() {
        super("Search by Blood Group", "Find donors who have a specific blood group", MENU_SEARCH);

        bloodGroupBox = UIStyle.createComboBox(StockHelper.BLOOD_GROUPS);
        searchButton = UIStyle.createPrimaryButton("Search");
        searchButton.addActionListener(this);

        switchButton = UIStyle.createSecondaryButton("Search by Location");
        switchButton.addActionListener(this);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchBar.setBackground(UIStyle.WHITE);
        searchBar.add(UIStyle.createLabel("Blood Group"));
        searchBar.add(bloodGroupBox);
        searchBar.add(searchButton);

        JPanel searchBox = new JPanel(new BorderLayout());
        searchBox.setBackground(UIStyle.WHITE);
        searchBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        searchBox.add(searchBar, BorderLayout.CENTER);
        searchBox.add(switchButton, BorderLayout.EAST);

        tableModel = UIStyle.createTableModel(DonorSearch.getTableColumns());
        JTable table = UIStyle.createTable(tableModel);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());
        UIStyle.setColumnWidth(table, 0, 50);
        UIStyle.setColumnWidth(table, 1, 180);
        UIStyle.setColumnWidth(table, 2, 50);

        resultLabel = UIStyle.createMutedLabel("Choose a blood group and click Search.");

        body.add(searchBox, BorderLayout.NORTH);
        body.add(UIStyle.createScrollPane(table), BorderLayout.CENTER);
        body.add(resultLabel, BorderLayout.SOUTH);

        defaultButton = searchButton;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton) {
            search();
        } else if (e.getSource() == switchButton) {
            openScreen(new SearchByLocationPanel());
        }
    }

    private void search() {
        String group = (String) bloodGroupBox.getSelectedItem();

        try {
            ArrayList<Donor> donors = DonorSearch.findDonors(group);
            DonorSearch.fillTable(tableModel, donors);
            resultLabel.setText(donors.size() + " donor(s) found with blood group " + group + ".");
        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }
}
