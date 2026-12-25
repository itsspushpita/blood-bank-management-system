package bloodbank.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

/**
 * Common read operations on the blood_stock table.
 */
public class StockHelper {

    /** All blood groups in display order. */
    public static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};

    /** A blood group with fewer units than this value is considered low. */
    public static final int LOW_STOCK_LIMIT = 5;

    /** Returns the available units of every blood group, keyed by blood group. */
    public static HashMap<String, Integer> getStockMap() throws SQLException {
        HashMap<String, Integer> stock = new HashMap<String, Integer>();
        String sql = "SELECT blood_group, units_available FROM blood_stock";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                stock.put(rs.getString("blood_group"), rs.getInt("units_available"));
            }
        }
        return stock;
    }

    /** Returns the available units of one blood group. */
    public static int getUnits(String bloodGroup) throws SQLException {
        String sql = "SELECT units_available FROM blood_stock WHERE blood_group = ?";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bloodGroup);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("units_available");
                }
            }
        }
        return 0;
    }

    /** Returns the stock_id of a blood group. */
    public static int getStockId(String bloodGroup) throws SQLException {
        String sql = "SELECT stock_id FROM blood_stock WHERE blood_group = ?";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bloodGroup);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock_id");
                }
            }
        }
        throw new SQLException("Blood group " + bloodGroup + " was not found in blood_stock.");
    }

    /** Returns true when the given number of units is below the low stock limit. */
    public static boolean isLow(int units) {
        return units < LOW_STOCK_LIMIT;
    }
}
