package bloodbank.util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Central place for colours, fonts and styled Swing components used across the application.
 */
public class UIStyle {

    // Colours
    public static final Color PRIMARY = new Color(198, 40, 40);
    public static final Color PRIMARY_DARK = new Color(150, 25, 25);
    public static final Color PRIMARY_LIGHT = new Color(255, 235, 238);
    public static final Color BACKGROUND = new Color(245, 246, 250);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(40, 40, 40);
    public static final Color MUTED = new Color(120, 120, 120);
    public static final Color BORDER = new Color(225, 227, 232);
    public static final Color SUCCESS = new Color(46, 125, 50);
    public static final Color WARNING = new Color(230, 120, 0);
    public static final Color DANGER = new Color(198, 40, 40);

    // Sidebar colours
    public static final Color SIDEBAR = new Color(31, 41, 55);
    public static final Color SIDEBAR_HOVER = new Color(55, 65, 81);
    public static final Color SIDEBAR_TEXT = new Color(209, 213, 219);
    public static final Color SIDEBAR_MUTED = new Color(130, 140, 155);

    // Fonts
    public static final String FONT_NAME = "Segoe UI";
    public static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, 24);
    public static final Font HEADING_FONT = new Font(FONT_NAME, Font.BOLD, 18);
    public static final Font NORMAL_FONT = new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font(FONT_NAME, Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font(FONT_NAME, Font.PLAIN, 12);

    /** Default size of the main screens. */
    public static final int SCREEN_WIDTH = 1200;
    public static final int SCREEN_HEIGHT = 720;
    public static final int SIDEBAR_WIDTH = 220;

    /** Applies the application theme. Called once at startup. */
    public static void applyTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Could not set the look and feel: " + e.getMessage());
        }
        UIManager.put("Label.font", NORMAL_FONT);
        UIManager.put("Button.font", BOLD_FONT);
        UIManager.put("TextField.font", NORMAL_FONT);
        UIManager.put("PasswordField.font", NORMAL_FONT);
        UIManager.put("ComboBox.font", NORMAL_FONT);
        UIManager.put("CheckBox.font", NORMAL_FONT);
        UIManager.put("Table.font", NORMAL_FONT);
        UIManager.put("TableHeader.font", BOLD_FONT);
        UIManager.put("OptionPane.messageFont", NORMAL_FONT);
        UIManager.put("OptionPane.buttonFont", BOLD_FONT);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", WHITE);
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.selectionBackground", PRIMARY_LIGHT);
        UIManager.put("ComboBox.selectionForeground", TEXT);
    }

    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BOLD_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL_FONT);
        label.setForeground(MUTED);
        return label;
    }

    /** Creates a label for displaying read-only values. */
    public static JLabel createValueLabel() {
        JLabel label = new JLabel("-");
        label.setFont(NORMAL_FONT);
        label.setForeground(TEXT);
        label.setOpaque(true);
        label.setBackground(BACKGROUND);
        label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return label;
    }

    private static Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 10, 7, 10));
    }

    public static JTextField createTextField() {
        JTextField field = new JTextField(20);
        field.setFont(NORMAL_FONT);
        field.setBorder(fieldBorder());
        return field;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(NORMAL_FONT);
        field.setBorder(fieldBorder());
        return field;
    }

    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<String>(items);
        box.setFont(NORMAL_FONT);
        box.setBackground(WHITE);
        box.setBorder(BorderFactory.createLineBorder(BORDER));
        box.setPreferredSize(new Dimension(200, 36));
        return box;
    }

    /** Creates the primary button used for the main action of a screen. */
    public static JButton createPrimaryButton(String text) {
        return createButton(text, PRIMARY, WHITE, PRIMARY_DARK);
    }

    /** Creates the secondary button used for less important actions. */
    public static JButton createSecondaryButton(String text) {
        JButton button = createButton(text, WHITE, PRIMARY, PRIMARY_LIGHT);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        return button;
    }

    /** Creates a green button used for actions such as Approve. */
    public static JButton createSuccessButton(String text) {
        return createButton(text, SUCCESS, WHITE, new Color(30, 95, 35));
    }

    /** Creates a light button used for dashboard quick actions. */
    public static JButton createMenuButton(String text) {
        JButton button = createButton(text, PRIMARY_LIGHT, PRIMARY_DARK, PRIMARY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(PRIMARY_DARK);
            }
        });
        return button;
    }

    /** Creates a sidebar menu button. The active button is highlighted in red. */
    public static JButton createSidebarButton(String text, boolean active) {
        Color background = active ? PRIMARY : SIDEBAR;
        Color foreground = active ? WHITE : SIDEBAR_TEXT;
        Color hover = active ? PRIMARY : SIDEBAR_HOVER;

        JButton button = createButton(text, background, foreground, hover);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(active ? BOLD_FONT : NORMAL_FONT);
        button.setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        return button;
    }

    /** Creates a flat button whose background changes on mouse hover. */
    private static JButton createButton(String text, Color background, Color foreground, Color hover) {
        JButton button = new JButton(text);
        button.setFont(BOLD_FONT);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorderPainted(true);

        // Disables the default pressed colour; the background colour is painted instead.
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(background);
            }
        });
        return button;
    }

    /** Creates a white card panel with a thin border. */
    public static JPanel createCard() {
        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(22, 28, 22, 28)));
        return card;
    }

    /** Creates a card with a heading and a short description. */
    public static JPanel createCard(String heading, String description) {
        JPanel card = createCard();

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setBackground(WHITE);
        top.add(createHeading(heading), BorderLayout.NORTH);
        top.add(createMutedLabel(description), BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);
        return card;
    }

    /** Creates an empty form panel. Rows are added with addFormRow(). */
    public static JPanel createFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(WHITE);
        return form;
    }

    /** Adds a label and an input field as one row of a form. */
    public static void addFormRow(JPanel form, String labelText, JComponent field) {
        int row = form.getComponentCount() / 2;

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.insets = new Insets(7, 0, 7, 20);
        form.add(createLabel(labelText), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(7, 0, 7, 0);
        form.add(field, c);
    }

    /** Wraps a form so that it stays at the top of its card. */
    public static JPanel keepAtTop(JPanel form) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBackground(WHITE);
        holder.add(form, BorderLayout.NORTH);
        return holder;
    }

    /** Creates a right-aligned row of buttons. */
    public static JPanel createButtonRow(JButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        row.setBackground(WHITE);
        for (JButton button : buttons) {
            row.add(button);
        }
        return row;
    }

    /** Creates a read-only table model. */
    public static DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(NORMAL_FONT);
        table.setRowHeight(32);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new PaddedCellRenderer());

        JTableHeader header = table.getTableHeader();
        header.setFont(BOLD_FONT);
        header.setBackground(SIDEBAR);
        header.setForeground(WHITE);
        header.setPreferredSize(new Dimension(0, 36));
        return table;
    }

    public static JScrollPane createScrollPane(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(WHITE);
        return scroll;
    }

    /** Sets the width of one table column. */
    public static void setColumnWidth(JTable table, int column, int width) {
        table.getColumnModel().getColumn(column).setPreferredWidth(width);
    }
}
