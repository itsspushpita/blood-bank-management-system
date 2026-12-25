package bloodbank.screens;

import bloodbank.util.UIStyle;
import javax.swing.JFrame;

/**
 * The main application window, opened after a successful login.
 * Only one MainFrame exists. Screens (BasePanel subclasses) are shown inside it,
 * so changing screens does not open a new window.
 */
public class MainFrame extends JFrame {

    private static MainFrame window;

    public MainFrame() {
        window = this;

        setTitle("Blood Bank Management System");
        setSize(UIStyle.SCREEN_WIDTH, UIStyle.SCREEN_HEIGHT);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        showScreen(new HomePanel());
    }

    /** Replaces the current screen with the given screen. */
    public static void showScreen(BasePanel screen) {
        window.setContentPane(screen);
        window.setTitle("Blood Bank Management System - " + screen.getScreenTitle());
        window.getRootPane().setDefaultButton(screen.getDefaultButton());
        window.revalidate();
        window.repaint();
    }

    /** Closes the main window and opens the login screen. */
    public static void closeAndShowLogin() {
        window.dispose();
        new LoginFrame().setVisible(true);
    }
}
