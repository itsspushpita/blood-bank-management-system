package bloodbank.database;

import bloodbank.model.Donor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;

/**
 * Reads donor records from the database.
 * The overloaded findDonors() methods search by blood group or by blood group and city.
 */
public class DonorSearch {

    /** Returns every donor in the database. */
    public static ArrayList<Donor> findAllDonors() throws SQLException {
        String sql = "SELECT * FROM donors ORDER BY donor_id";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return readDonors(ps);
        }
    }

    /** Searches donors by blood group. */
    public static ArrayList<Donor> findDonors(String bloodGroup) throws SQLException {
        String sql = "SELECT * FROM donors WHERE blood_group = ? ORDER BY name";

        try (Connection con = ConnectionProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bloodGroup);
            return readDonors(ps);
        }
    }

    /** Searches donors by city (partial match). Pass "Any" as bloodGroup to include all blood groups. */
    public static ArrayList<Donor> findDonors(String bloodGroup, String city) throws SQLException {
        try (Connection con = ConnectionProvider.getConnection()) {

            PreparedStatement ps;
            if (bloodGroup.equals("Any")) {
                ps = con.prepareStatement(
                        "SELECT * FROM donors WHERE city LIKE ? ORDER BY name");
                ps.setString(1, "%" + city + "%");
            } else {
                ps = con.prepareStatement(
                        "SELECT * FROM donors WHERE blood_group = ? AND city LIKE ? ORDER BY name");
                ps.setString(1, bloodGroup);
                ps.setString(2, "%" + city + "%");
            }

            ArrayList<Donor> donors = readDonors(ps);
            ps.close();
            return donors;
        }
    }

    /** Executes the query and converts each row into a Donor object. */
    private static ArrayList<Donor> readDonors(PreparedStatement ps) throws SQLException {
        ArrayList<Donor> donors = new ArrayList<Donor>();

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Donor donor = new Donor(
                        rs.getInt("donor_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("contact"),
                        rs.getString("blood_group"),
                        rs.getString("city"),
                        rs.getString("availability"));
                donors.add(donor);
            }
        }
        return donors;
    }

    /** Fills a table model with the given donors. */
    public static void fillTable(DefaultTableModel model, ArrayList<Donor> donors) {
        model.setRowCount(0);

        for (Donor donor : donors) {
            model.addRow(new Object[]{
                donor.getDonorId(),
                donor.getName(),
                donor.getAge(),
                donor.getContact(),
                donor.getBloodGroup(),
                donor.getCity(),
                donor.getAvailability()
            });
        }
    }

    /** Column names used by donor tables. */
    public static String[] getTableColumns() {
        return new String[]{"ID", "Name", "Age", "Contact", "Blood Group", "City", "Availability"};
    }
}
