package bloodbank.screens;

import bloodbank.database.DonorSearch;
import bloodbank.model.Donor;
import bloodbank.util.MessageBox;
import bloodbank.util.StatusCellRenderer;
import bloodbank.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Screen that lists all registered donors.
 */
public class AllDonorsPanel extends BasePanel {

    private DefaultTableModel tableModel;
    private JLabel totalLabel;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton refreshButton;

    public AllDonorsPanel() {
        super("All Donor Details", "List of every registered blood donor", MENU_DONORS);

        totalLabel = UIStyle.createHeading("Total donors: 0");

        addButton = UIStyle.createPrimaryButton("+ Add Donor");
        updateButton = UIStyle.createSecondaryButton("Update Donor");
        deleteButton = UIStyle.createSecondaryButton("Delete Donor");
        refreshButton = UIStyle.createSecondaryButton("Refresh");

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.add(totalLabel, BorderLayout.WEST);
        topBar.add(createActionBar(refreshButton, deleteButton, updateButton, addButton), BorderLayout.EAST);

        tableModel = UIStyle.createTableModel(DonorSearch.getTableColumns());
        JTable table = UIStyle.createTable(tableModel);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());
        UIStyle.setColumnWidth(table, 0, 50);
        UIStyle.setColumnWidth(table, 1, 180);
        UIStyle.setColumnWidth(table, 2, 50);

        body.add(topBar, BorderLayout.NORTH);
        body.add(UIStyle.createScrollPane(table), BorderLayout.CENTER);

        loadDonors();
    }

    private void loadDonors() {
        try {
            ArrayList<Donor> donors = DonorSearch.findAllDonors();
            DonorSearch.fillTable(tableModel, donors);
            totalLabel.setText("Total donors: " + donors.size());
        } catch (SQLException e) {
            MessageBox.showDatabaseError(this, e);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            openScreen(new AddDonorPanel());
        } else if (e.getSource() == updateButton) {
            openScreen(new UpdateDonorPanel());
        } else if (e.getSource() == deleteButton) {
            openScreen(new DeleteDonorPanel());
        } else if (e.getSource() == refreshButton) {
            loadDonors();
        }
    }
}
