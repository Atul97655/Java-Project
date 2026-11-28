import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the PostgreSQL JDBC connection for CampusERP.
 * Keeps database connection settings in one place so other classes
 * can obtain a Connection without duplicating URL or credential logic.
 */
public class DatabaseConnection {

    // Default local PostgreSQL settings (easy to change or override in memory)
    private static String host = "localhost";
    private static String port = "5432";
    private static String databaseName = "campus_erp";

    // Placeholder credentials - replace locally or set at runtime; never commit real passwords
    private static String username = "YOUR_DB_USERNAME";
    private static String password = "YOUR_DB_PASSWORD";

    /**
     * Updates all connection settings in memory for the current session.
     */
    public static void configure(String dbHost, String dbPort, String dbName, String dbUser, String dbPassword) {
        if (dbHost != null && !dbHost.trim().isEmpty()) {
            host = dbHost.trim();
        }
        if (dbPort != null && !dbPort.trim().isEmpty()) {
            port = dbPort.trim();
        }
        if (dbName != null && !dbName.trim().isEmpty()) {
            databaseName = dbName.trim();
        }
        if (dbUser != null && !dbUser.trim().isEmpty()) {
            username = dbUser.trim();
        }
        if (dbPassword != null) {
            password = dbPassword;
        }
    }

    /**
     * Updates only the username and password in memory for the current session.
     */
    public static void setCredentials(String dbUser, String dbPassword) {
        if (dbUser != null && !dbUser.trim().isEmpty()) {
            username = dbUser.trim();
        }
        if (dbPassword != null) {
            password = dbPassword;
        }
    }

    /**
     * Builds the PostgreSQL JDBC connection URL.
     */
    public static String getJdbcUrl() {
        return "jdbc:postgresql://" + host + ":" + port + "/" + databaseName;
    }

    /**
     * Opens and returns a connection to the PostgreSQL database.
     *
     * @return an active JDBC Connection
     * @throws SQLException if the driver is missing or connection fails
     */
    public static Connection connect() throws SQLException {
        String url = getJdbcUrl();
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Safely closes a JDBC Connection without throwing an exception.
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Warning: Could not close database connection: " + e.getMessage());
            }
        }
    }
}
