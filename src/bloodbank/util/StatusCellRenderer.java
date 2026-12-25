package bloodbank.util;

import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;

/**
 * Table cell renderer that colours status values (Available, OK, Approved, Pending, Low, Rejected).
 */
public class StatusCellRenderer extends PaddedCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        String text = String.valueOf(value);
        setFont(getFont().deriveFont(Font.BOLD));

        if (text.equals("Available") || text.equals("OK") || text.equals("Approved")) {
            setForeground(UIStyle.SUCCESS);
        } else if (text.equals("Pending")) {
            setForeground(UIStyle.WARNING);
        } else {
            setForeground(UIStyle.DANGER);
        }
        return this;
    }
}
