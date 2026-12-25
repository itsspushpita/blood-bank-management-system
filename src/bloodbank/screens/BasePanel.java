package bloodbank.screens;

import bloodbank.util.BloodDropIcon;
import bloodbank.util.MessageBox;
import bloodbank.util.Session;
import bloodbank.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Abstract parent class of all main screens.
 * Provides the sidebar menu, the header and common navigation methods.
 * Subclasses add their content to the body panel and implement actionPerformed().
 * Screens are displayed inside the single application window (MainFrame).
 */
public abstract class BasePanel extends JPanel implements ActionListener {

    public static final String MENU_DASHBOARD = "Dashboard";
    public static final String MENU_DONORS = "Donors";
    public static final String MENU_STOCK = "Blood Stock";
    public static final String MENU_DONATIONS = "Donations";
    public static final String MENU_SEARCH = "Search Donors";
    public static final String MENU_REQUESTS = "Patient Requests";
    public static final String MENU_REPORTS = "Reports";
    public static final String MENU_ADMINS = "Administrators";
    public static final String MENU_LOGOUT = "Logout";

    /** Content area of the screen. */
    protected JPanel body;

    /** Sidebar item highlighted for this screen. */
    private String activeMenu;

    /** Screen title, also used as the window title. */
    private String screenTitle;

    /** Button activated when Enter is pressed (optional). */
    protected JButton defaultButton;

    /**
     * @param title      screen title shown in the header
     * @param subtitle   short description shown below the title
     * @param activeMenu sidebar item to highlight
     */
    public BasePanel(String title, String subtitle, String activeMenu) {
        this.activeMenu = activeMenu;
        this.screenTitle = title;
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        body = new JPanel(new BorderLayout(0, 20));
        body.setBackground(UIStyle.BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.add(createHeader(title, subtitle), BorderLayout.NORTH);
        rightSide.add(body, BorderLayout.CENTER);
        add(rightSide, BorderLayout.CENTER);
    }

    /** Creates the sidebar with the logo, menu items and logout button. */
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UIStyle.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(UIStyle.SIDEBAR_WIDTH, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        JLabel logo = new JLabel("Blood Bank");
        logo.setIcon(new BloodDropIcon(30, UIStyle.PRIMARY));
        logo.setIconTextGap(10);
        logo.setFont(new Font(UIStyle.FONT_NAME, Font.BOLD, 20));
        logo.setForeground(UIStyle.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 6, 26, 0));

        JLabel menuTitle = new JLabel("MENU");
        menuTitle.setFont(UIStyle.SMALL_FONT);
        menuTitle.setForeground(UIStyle.SIDEBAR_MUTED);
        menuTitle.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 0));

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 4));
        menu.setOpaque(false);
        menu.add(createMenuButton(MENU_DASHBOARD));
        menu.add(createMenuButton(MENU_DONORS));
        menu.add(createMenuButton(MENU_STOCK));
        menu.add(createMenuButton(MENU_DONATIONS));
        menu.add(createMenuButton(MENU_SEARCH));
        menu.add(createMenuButton(MENU_REQUESTS));
        menu.add(createMenuButton(MENU_REPORTS));
        menu.add(createMenuButton(MENU_ADMINS));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(logo, BorderLayout.NORTH);
        top.add(menuTitle, BorderLayout.CENTER);
        top.add(menu, BorderLayout.SOUTH);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.SIDEBAR_HOVER));
        JPanel logoutHolder = new JPanel(new BorderLayout());
        logoutHolder.setOpaque(false);
        logoutHolder.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        logoutHolder.add(createMenuButton(MENU_LOGOUT), BorderLayout.CENTER);
        bottom.add(logoutHolder, BorderLayout.CENTER);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    /** Creates a sidebar button that opens the matching screen. */
    private JButton createMenuButton(final String menuName) {
        boolean active = menuName.equals(activeMenu);
        JButton button = UIStyle.createSidebarButton(menuName, active);

        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openMenu(menuName);
            }
        });
        return button;
    }

    /** Opens the screen for the selected sidebar item. */
    private void openMenu(String menuName) {
        if (menuName.equals(MENU_LOGOUT)) {
            logout();
        } else if (menuName.equals(MENU_DASHBOARD)) {
            openScreen(new HomePanel());
        } else if (menuName.equals(MENU_DONORS)) {
            openScreen(new AllDonorsPanel());
        } else if (menuName.equals(MENU_STOCK)) {
            openScreen(new StockDetailsPanel());
        } else if (menuName.equals(MENU_DONATIONS)) {
            openScreen(new DonationPanel());
        } else if (menuName.equals(MENU_SEARCH)) {
            openScreen(new SearchByBloodGroupPanel());
        } else if (menuName.equals(MENU_REQUESTS)) {
            openScreen(new PatientRequestPanel());
        } else if (menuName.equals(MENU_REPORTS)) {
            openScreen(new ReportPanel());
        } else if (menuName.equals(MENU_ADMINS)) {
            openScreen(new AdminPanel());
        }
    }

    /** Asks for confirmation and returns to the login screen. */
    private void logout() {
        if (MessageBox.confirm(this, "Do you want to logout?")) {
            Session.logout();
            MainFrame.closeAndShowLogin();
        }
    }

    /** Creates the header with the screen title and the logged-in user. */
    private JPanel createHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER),
                BorderFactory.createEmptyBorder(14, 28, 14, 28)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIStyle.TITLE_FONT);
        titleLabel.setForeground(UIStyle.TEXT);

        JPanel textPanel = new JPanel(new BorderLayout(0, 2));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(UIStyle.createMutedLabel(subtitle), BorderLayout.SOUTH);
        header.add(textPanel, BorderLayout.WEST);

        String username = Session.getUsername();
        if (username == null) {
            username = "admin";
        }

        JLabel avatar = new JLabel(username.substring(0, 1).toUpperCase(), SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(UIStyle.PRIMARY_LIGHT);
        avatar.setForeground(UIStyle.PRIMARY_DARK);
        avatar.setFont(UIStyle.BOLD_FONT);
        avatar.setPreferredSize(new Dimension(34, 34));

        JLabel nameLabel = new JLabel(username);
        nameLabel.setFont(UIStyle.BOLD_FONT);
        nameLabel.setForeground(UIStyle.TEXT);

        JPanel userPanel = new JPanel(new BorderLayout(10, 0));
        userPanel.setOpaque(false);
        userPanel.add(avatar, BorderLayout.WEST);
        userPanel.add(nameLabel, BorderLayout.CENTER);

        JPanel userHolder = new JPanel(new GridBagLayout());
        userHolder.setOpaque(false);
        userHolder.add(userPanel);
        header.add(userHolder, BorderLayout.EAST);

        return header;
    }

    /** Shows another screen in the application window. */
    protected void openScreen(BasePanel screen) {
        MainFrame.showScreen(screen);
    }

    public String getScreenTitle() {
        return screenTitle;
    }

    public JButton getDefaultButton() {
        return defaultButton;
    }

    /** Places a card in the centre of the content area. */
    protected void showInCenter(JPanel card) {
        body.setLayout(new GridBagLayout());
        body.add(card);
    }

    /** Creates a right-aligned action bar and registers this screen as the listener. */
    protected JPanel createActionBar(JButton... buttons) {
        JPanel bar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        bar.setOpaque(false);
        for (JButton button : buttons) {
            button.addActionListener(this);
            bar.add(button);
        }
        return bar;
    }
}
