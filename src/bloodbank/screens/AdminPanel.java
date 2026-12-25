package bloodbank.screens;

import bloodbank.database.ConnectionProvider;
import bloodbank.util.MessageBox;
import bloodbank.util.PasswordUtil;
import bloodbank.util.UIStyle;
import bloodbank.util.Validator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Screen for viewing administrator accounts and adding new ones.
 * Only a logged-in administrator can create another account.
 */
public class AdminPanel extends BasePanel {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JButton addButton;
    private DefaultTableModel tableModel;

    public AdminPanel() {
        super("Administrators", "Manage the accounts that can log in to the system", MENU_ADMINS);
        body.setLayout(new BorderLayout(20, 0));

        body.add(createFormCard(), BorderLayout.WEST);
        body.add(createListCard(), BorderLayout.CENTER);

        loadAdmins();
    }

    private JPanel createFormCard() {
        usernameField = UIStyle.createTextField();
        passwordField = UIStyle.createPasswordField();
        confirmField = UIStyle.createPasswordField();
        usernameField.setColumns(12);
        passwordField.setColumns(12);
        confirmField.setColumns(12);

        JPanel form = UIStyle.createFormPanel();
        UIStyle.addFormRow(form, "Username", usernameField);
        UIStyle.addFormRow(form, "Password", passwordField);
        UIStyle.addFormRow(form, "Confirm", confirmField);

        addButton = UIStyle.createPrimaryButton("Add Administrator");
        addButton.addActionListener(this);
        defaultButton = addButton;

        JPanel card = UIStyle.createCard("New Administrator",
                "Password must have at least 6 characters.");
        card.setPreferredSize(new Dimension(360, 0));
        card.add(UIStyle.keepAtTop(form), BorderLayout.CENTER);
        card.add(UIStyle.createButtonRow(addButton), BorderLayout.SOUTH);
        return card;
    }

    private JPanel createListCard() {
        tableModel = UIStyle.createTableModel(new String[]{"ID", "Username"});
        JTable table = UIStyle.createTable(tableModel);
        UIStyle.setColumnWidth(table, 0, 60);
        UIStyle.setColumnWidth(table, 1, 400);

        JPanel card = UIStyle.createCard("All Administrators", "Accounts that can log in to the system.");
        card.add(UIStyle.createScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            addAdmin();
        }
    }

    /** Validates the input and saves the new administrator. */
    private void addAdmin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (Validator.isEmpty(username) || username.length() < 3) {
            MessageBox.showWarning(this, "Username must have at least 3 characters.");
            return;
        }
        if (username.contains(" ")) {
            MessageBox.showWarning(this, "Username cannot contain spaces.");
            return;
        }
        if (password.length() < 6) {
            MessageBox.showWarning(this, "Password must have at least 6 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            MessageBox.showWarning(this, "The two passwords do not match.");
            return;
        }

        try (Connection con = ConnectionProvider.getConnection()) {

            PreparedStatement check = con.prepareStatement("SELECT admin_id FROM admin WHERE username = ?");
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            boolean exists = rs.next();
            rs.close();
            check.close();

            if (exists) {
                MessageBox.showWarning(this, "This username is already taken. Please choose another one.");
                return;
            }

            PreparedStatement insert = con.prepareStatement(
                    "INSERT INTO admin (username, password) VALUES (?, ?)");
            insert.setString(1, username);
            insert.setString(2, PasswordUtil.hash(password));
            insert.executeUpdate();
            insert.close();

            MessageBox.showInfo(this, "Administrator '" + username + "' added successfully.");
            clearForm();
            loadAdmins();

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    /** Loads all administrator accounts. Passwords are never shown. */
    private void loadAdmins() {
        String sql = "SELECT admin_id, username FROM admin ORDER BY admin_id";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("admin_id"), rs.getString("username")});
            }

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }

    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        confirmField.setText("");
        usernameField.requestFocus();
    }
}
