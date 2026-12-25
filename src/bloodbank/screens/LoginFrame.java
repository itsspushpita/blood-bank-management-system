package bloodbank.screens;

import bloodbank.database.ConnectionProvider;
import bloodbank.util.BloodDropIcon;
import bloodbank.util.MessageBox;
import bloodbank.util.PasswordUtil;
import bloodbank.util.Session;
import bloodbank.util.UIStyle;
import bloodbank.util.Validator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Login screen for administrators.
 */
public class LoginFrame extends JFrame implements ActionListener {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPasswordBox;
    private JButton loginButton;

    public LoginFrame() {
        setTitle("Blood Bank Management System - Login");
        setSize(900, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));

        add(createBrandPanel());
        add(createLoginPanel());

        getRootPane().setDefaultButton(loginButton);
    }

    /** Creates the left-hand brand panel with the logo and application name. */
    private JPanel createBrandPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIStyle.SIDEBAR);

        JPanel content = new JPanel(new BorderLayout(0, 6));
        content.setOpaque(false);

        JLabel logo = new JLabel(new BloodDropIcon(90, UIStyle.PRIMARY), SwingConstants.CENTER);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        JLabel title = new JLabel("Blood Bank", SwingConstants.CENTER);
        title.setFont(new java.awt.Font(UIStyle.FONT_NAME, java.awt.Font.BOLD, 34));
        title.setForeground(UIStyle.WHITE);

        JLabel subtitle = new JLabel("Management System", SwingConstants.CENTER);
        subtitle.setFont(new java.awt.Font(UIStyle.FONT_NAME, java.awt.Font.PLAIN, 20));
        subtitle.setForeground(UIStyle.SIDEBAR_TEXT);

        JLabel slogan = new JLabel("Donate blood, save lives.", SwingConstants.CENTER);
        slogan.setFont(UIStyle.NORMAL_FONT);
        slogan.setForeground(UIStyle.SIDEBAR_MUTED);
        slogan.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JPanel names = new JPanel(new GridLayout(2, 1));
        names.setOpaque(false);
        names.add(title);
        names.add(subtitle);

        content.add(logo, BorderLayout.NORTH);
        content.add(names, BorderLayout.CENTER);
        content.add(slogan, BorderLayout.SOUTH);
        panel.add(content);
        return panel;
    }

    /** Creates the login form panel. */
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIStyle.WHITE);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setBackground(UIStyle.WHITE);
        form.setPreferredSize(new Dimension(320, 330));

        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(UIStyle.TITLE_FONT);
        heading.setForeground(UIStyle.TEXT);

        usernameField = UIStyle.createTextField();
        passwordField = UIStyle.createPasswordField();

        showPasswordBox = new JCheckBox("Show password");
        showPasswordBox.setBackground(UIStyle.WHITE);
        showPasswordBox.setForeground(UIStyle.MUTED);
        showPasswordBox.addActionListener(this);

        loginButton = UIStyle.createPrimaryButton("Login");
        loginButton.addActionListener(this);

        form.add(heading);
        form.add(UIStyle.createMutedLabel("Please login to manage the blood bank."));
        form.add(UIStyle.createLabel("Username"));
        form.add(usernameField);
        form.add(UIStyle.createLabel("Password"));
        form.add(passwordField);
        form.add(showPasswordBox);
        form.add(loginButton);

        panel.add(form);
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            login();
        } else if (e.getSource() == showPasswordBox) {
            if (showPasswordBox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('*');
            }
        }
    }

    /** Checks the username and password in the database. */
    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (Validator.isEmpty(username) || Validator.isEmpty(password)) {
            MessageBox.showWarning(this, "Please enter both username and password.");
            return;
        }

        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Session.login(username);
                    new MainFrame().setVisible(true);
                    dispose();
                } else {
                    MessageBox.showError(this, "Incorrect username or password.");
                    passwordField.setText("");
                }
            }

        } catch (SQLException ex) {
            MessageBox.showDatabaseError(this, ex);
        }
    }
}
