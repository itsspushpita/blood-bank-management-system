package bloodbank;

import bloodbank.screens.LoginFrame;
import bloodbank.util.UIStyle;

/**
 * Entry point of the Blood Bank Management System.
 */
public class Main {

    public static void main(String[] args) {
        UIStyle.applyTheme();
        new LoginFrame().setVisible(true);
    }
}
