package bloodbank.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Helper methods for showing dialog messages.
 */
public class MessageBox {

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Shows a database error with common troubleshooting steps. */
    public static void showDatabaseError(Component parent, SQLException e) {
        String message = "A database error occurred.\n\n"
                + "Please make sure that:\n"
                + "  1. MySQL is running in the XAMPP Control Panel.\n"
                + "  2. The 'bloodbank' database has been imported.\n"
                + "  3. The MySQL Connector/J JAR is added to the project libraries.\n\n"
                + "Details: " + e.getMessage();
        JOptionPane.showMessageDialog(parent, message, "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Shows a Yes/No dialog and returns true if Yes is selected. */
    public static boolean confirm(Component parent, String message) {
        int answer = JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }
}
