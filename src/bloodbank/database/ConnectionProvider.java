package bloodbank.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides the JDBC connection to the MySQL database.
 * Update USERNAME and PASSWORD if the local MySQL server uses different credentials.
 */
public class ConnectionProvider {

    private static final String URL = "jdbc:mysql://localhost:3306/bloodbank";

    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    /** Returns a new database connection. The caller is responsible for closing it. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
