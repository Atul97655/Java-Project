import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Minimal standalone test to verify PostgreSQL JDBC connectivity
 * before building the CampusERP modules.
 */
public class ConnectionTest {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== CampusERP PostgreSQL Connection Test ===");
        System.out.println("Target URL: " + DatabaseConnection.getJdbcUrl());

        System.out.print("Enter PostgreSQL username: ");
        String user = scanner.nextLine();

        System.out.print("Enter PostgreSQL password: ");
        String pass = scanner.nextLine();

        DatabaseConnection.setCredentials(user, pass);

        Connection conn = null;
        try {
            System.out.println("Connecting to PostgreSQL...");
            conn = DatabaseConnection.connect();
            if (conn != null && !conn.isClosed()) {
                System.out.println("SUCCESS: Connected to the campus_erp database!");
            }
        } catch (SQLException e) {
            System.out.println("CONNECTION FAILED: Could not connect to PostgreSQL.");
            System.out.println("Reason: " + e.getMessage());
            System.out.println("Check that PostgreSQL is running, campus_erp exists,");
            System.out.println("credentials are correct, and the PostgreSQL JDBC JAR is on the classpath.");
        } finally {
            DatabaseConnection.closeConnection(conn);
            scanner.close();
        }
    }
}
