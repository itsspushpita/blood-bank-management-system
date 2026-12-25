package bloodbank.screens;

import bloodbank.database.DonorSearch;
import bloodbank.database.StockHelper;
import bloodbank.model.Donor;
import bloodbank.util.MessageBox;
import bloodbank.util.StatusCellRenderer;
import bloodbank.util.UIStyle;
import bloodbank.util.Validator;
import java.awt.BorderLayout;
import java.awt.Dimension;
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
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Screen for searching donors by city, with an optional blood group filter.
 */
public class SearchByLocationPanel extends BasePanel {

    private JTextField cityField;
    private JComboBox<String> bloodGroupBox;
    private JButton searchButton;
    private JButton switchButton;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;

    public SearchByLocationPanel() {
        super("Search by Location", "Find donors in a city or area", MENU_SEARCH);

        cityField = UIStyle.createTextField();
        cityField.setPreferredSize(new Dimension(220, 36));

        String[] groups = new String[StockHelper.BLOOD_GROUPS.length + 1];
        groups[0] = "Any";
        for (int i = 0; i < StockHelper.BLOOD_GROUPS.length; i++) {
            groups[i + 1] = StockHelper.BLOOD_GROUPS[i];
        }
        bloodGroupBox = UIStyle.createComboBox(groups);
        bloodGroupBox.setPreferredSize(new Dimension(110, 36));

        searchButton = UIStyle.createPrimaryButton("Search");
        searchButton.addActionListener(this);

        switchButton = UIStyle.createSecondaryButton("Search by Blood Group");
        switchButton.addActionListener(this);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchBar.setBackground(UIStyle.WHITE);
        searchBar.add(UIStyle.createLabel("City"));
        searchBar.add(cityField);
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

        resultLabel = UIStyle.createMutedLabel("Type a city name (for example Dhaka) and click Search.");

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
            openScreen(new SearchByBloodGroupPanel());
        }
    }

    private void search() {
        String city = cityField.getText().trim();
        String group = (String) bloodGroupBox.getSelectedItem();

        if (Validator.isEmpty(city)) {
            MessageBox.showWarning(this, "Please enter a city name.");
            return;
        }

        try {
            ArrayList<Donor> donors = DonorSearch.findDonors(group, city);
            DonorSearch.fillTable(tableModel, donors);
            resultLabel.setText(donors.size() + " donor(s) found in \"" + city + "\".");
        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }
}
