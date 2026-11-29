import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * =============================================================================
 * CampusERP — Mini College ERP System (Unified Single-File Edition)
 * =============================================================================
 * A beginner-friendly, educational desktop College ERP application built using
 * Java, Java Swing, JDBC, and PostgreSQL, aligned with the OOPS using Java
 * (CS2001) third semester syllabus.
 * =============================================================================
 */
public class CampusERP {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Main());
    }
}

/**
 * Application entry point for CampusERP.
 * Implements Runnable so the GUI is launched cleanly on the Swing
 * Event Dispatch Thread without using anonymous classes or lambdas.
 */
class Main implements Runnable {

    public void run() {
        ERPFrame frame = new ERPFrame();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Main());
    }
}

// =============================================================================
// Student Model
// =============================================================================

/**
 * Model class representing a Student record in CampusERP.
 * Demonstrates encapsulation using private fields, constructors,
 * getters/setters, and toString() method overriding.
 */
class Student {

    private int studentId;
    private String rollNumber;
    private String name;
    private String department;
    private int semester;

    public Student() {
    }

    public Student(int studentId, String rollNumber, String name, String department, int semester) {
        this.studentId = studentId;
        this.rollNumber = rollNumber;
        this.name = name;
        this.department = department;
        this.semester = semester;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String toString() {
        return rollNumber + " - " + name + " (" + department + ", Sem " + semester + ")";
    }
}

// =============================================================================
// Database Connection Layer
// =============================================================================

/**
 * Manages the PostgreSQL JDBC connection for CampusERP.
 * Keeps database connection settings in one place so other classes
 * can obtain a Connection without duplicating URL or credential logic.
 */
class DatabaseConnection {

    private static String host = "localhost";
    private static String port = "5432";
    private static String databaseName = "campus_erp";

    private static String username = "postgres";
    private static String password = "YOUR_DB_PASSWORD";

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

    public static void setCredentials(String dbUser, String dbPassword) {
        if (dbUser != null && !dbUser.trim().isEmpty()) {
            username = dbUser.trim();
        }
        if (dbPassword != null) {
            password = dbPassword;
        }
    }

    public static String getJdbcUrl() {
        return "jdbc:postgresql://" + host + ":" + port + "/" + databaseName;
    }

    public static Connection connect() throws SQLException {
        String url = getJdbcUrl();
        return DriverManager.getConnection(url, username, password);
    }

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

// =============================================================================
// Database Operations Layer (ERPDatabase)
// =============================================================================

/**
 * Handles all PostgreSQL JDBC operations for CampusERP.
 * Keeps SQL queries separate from Swing GUI classes.
 * Uses PreparedStatement, ResultSet, ArrayList, and try-catch-finally.
 */
class ERPDatabase {

    private void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                // Ignore close error
            }
        }
    }

    private void closeStatement(PreparedStatement ps) {
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                // Ignore close error
            }
        }
    }

    public boolean testConnection() throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.connect();
            return conn != null && !conn.isClosed();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    // Dashboard Queries
    public int getTotalStudents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public String getOverallAttendanceText() throws SQLException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END), 0) FROM attendance";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                int total = rs.getInt(1);
                int present = rs.getInt(2);
                if (total == 0) {
                    return "N/A";
                }
                double pct = (present * 100.0) / total;
                return String.format("%.2f%%", pct);
            }
            return "N/A";
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public int getTotalFeesCollected() throws SQLException {
        String sql = "SELECT COALESCE(SUM(paid_amount), 0) FROM fees";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public int getTotalPendingFees() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_fee - paid_amount), 0) FROM fees";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    // Student Queries
    public ArrayList<Student> getAllStudents() throws SQLException {
        String sql = "SELECT student_id, roll_number, name, department, semester FROM students ORDER BY student_id ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        ArrayList<Student> list = new ArrayList<Student>();
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Student s = new Student(
                    rs.getInt("student_id"),
                    rs.getString("roll_number"),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getInt("semester")
                );
                list.add(s);
            }
            return list;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public ArrayList<Student> searchStudents(String keyword) throws SQLException {
        String sql = "SELECT student_id, roll_number, name, department, semester FROM students " +
                     "WHERE LOWER(roll_number) LIKE LOWER(?) OR LOWER(name) LIKE LOWER(?) " +
                     "ORDER BY student_id ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        ArrayList<Student> list = new ArrayList<Student>();
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            rs = ps.executeQuery();
            while (rs.next()) {
                Student s = new Student(
                    rs.getInt("student_id"),
                    rs.getString("roll_number"),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getInt("semester")
                );
                list.add(s);
            }
            return list;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public void addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (roll_number, name, department, semester) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setString(1, student.getRollNumber().trim());
            ps.setString(2, student.getName().trim());
            ps.setString(3, student.getDepartment().trim());
            ps.setInt(4, student.getSemester());
            ps.executeUpdate();
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public boolean updateStudent(Student student) throws SQLException {
        String sql = "UPDATE students SET roll_number = ?, name = ?, department = ?, semester = ? WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setString(1, student.getRollNumber().trim());
            ps.setString(2, student.getName().trim());
            ps.setString(3, student.getDepartment().trim());
            ps.setInt(4, student.getSemester());
            ps.setInt(5, student.getStudentId());
            int rows = ps.executeUpdate();
            return rows > 0;
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public boolean hasDependentRecords(int studentId) throws SQLException {
        String[] tables = {"attendance", "results", "fees"};
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            for (int i = 0; i < tables.length; i++) {
                String sql = "SELECT 1 FROM " + tables[i] + " WHERE student_id = ? LIMIT 1";
                ps = conn.prepareStatement(sql);
                ps.setInt(1, studentId);
                rs = ps.executeQuery();
                if (rs.next()) {
                    return true;
                }
                closeResultSet(rs);
                closeStatement(ps);
            }
            return false;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public boolean deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    // Attendance Queries
    public void markAttendance(int studentId, Date attendanceDate, String status) throws SQLException {
        String sql = "INSERT INTO attendance (student_id, attendance_date, status) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setDate(2, attendanceDate);
            ps.setString(3, status);
            ps.executeUpdate();
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public boolean updateAttendance(int studentId, Date attendanceDate, String status) throws SQLException {
        String sql = "UPDATE attendance SET status = ? WHERE student_id = ? AND attendance_date = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, studentId);
            ps.setDate(3, attendanceDate);
            int rows = ps.executeUpdate();
            return rows > 0;
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public ArrayList<String> getAttendanceHistory(int studentId) throws SQLException {
        String sql = "SELECT attendance_date, status FROM attendance WHERE student_id = ? ORDER BY attendance_date DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        ArrayList<String> history = new ArrayList<String>();
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Date d = rs.getDate("attendance_date");
                String st = rs.getString("status");
                history.add(d.toString() + " : " + st);
            }
            return history;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public String getStudentAttendancePercentage(int studentId) throws SQLException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END), 0) " +
                     "FROM attendance WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            if (rs.next()) {
                int total = rs.getInt(1);
                int present = rs.getInt(2);
                if (total == 0) {
                    return "No attendance marked yet.";
                }
                double pct = (present * 100.0) / total;
                return String.format("%.2f%% (%d of %d days present)", pct, present, total);
            }
            return "No attendance marked yet.";
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    // Results Queries
    public void addResult(int studentId, int semester, String subject, int marks) throws SQLException {
        String sql = "INSERT INTO results (student_id, semester, subject, marks) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            ps.setString(3, subject.trim());
            ps.setInt(4, marks);
            ps.executeUpdate();
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public boolean updateResult(int studentId, int semester, String subject, int marks) throws SQLException {
        String sql = "UPDATE results SET marks = ? WHERE student_id = ? AND semester = ? AND subject = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, marks);
            ps.setInt(2, studentId);
            ps.setInt(3, semester);
            ps.setString(4, subject.trim());
            int rows = ps.executeUpdate();
            return rows > 0;
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public String getResultsSummary(int studentId, int semester) throws SQLException {
        String sql = "SELECT subject, marks FROM results WHERE student_id = ? AND semester = ? ORDER BY subject ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-30s %-8s %-8s %-8s\n", "Subject", "Marks", "Grade", "Status"));
            sb.append("----------------------------------------------------------\n");

            int count = 0;
            int total = 0;
            boolean hasFail = false;

            while (rs.next()) {
                count++;
                String sub = rs.getString("subject");
                int m = rs.getInt("marks");
                total += m;
                String grade = calculateGrade(m);
                String status = (m >= 40) ? "PASS" : "FAIL";
                if (m < 40) {
                    hasFail = true;
                }
                sb.append(String.format("%-30s %-8d %-8s %-8s\n", sub, m, grade, status));
            }

            if (count == 0) {
                return "No marks found for semester " + semester + ".";
            }

            double avg = (double) total / count;
            sb.append("----------------------------------------------------------\n");
            sb.append(String.format("Total Marks: %d / %d\n", total, (count * 100)));
            sb.append(String.format("Average:     %.2f%%\n", avg));
            sb.append(String.format("Final Grade: %s\n", calculateGrade(avg)));
            sb.append(String.format("Status:      %s\n", (hasFail ? "FAILED (Backlog in subject)" : "PASSED")));
            return sb.toString();
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public String calculateGrade(double marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 40) return "D";
        return "F";
    }

    // Fee Queries
    public String setTotalFee(int studentId, int semester, int totalFee) throws SQLException {
        int[] existing = getFeeDetails(studentId, semester);
        if (existing != null) {
            int currentPaid = existing[1];
            if (totalFee < currentPaid) {
                return "FAIL: New total fee (Rs. " + totalFee + ") cannot be less than already paid amount (Rs. " + currentPaid + ").";
            }
            String updateSql = "UPDATE fees SET total_fee = ? WHERE student_id = ? AND semester = ?";
            Connection conn = null;
            PreparedStatement ps = null;
            try {
                conn = DatabaseConnection.connect();
                ps = conn.prepareStatement(updateSql);
                ps.setInt(1, totalFee);
                ps.setInt(2, studentId);
                ps.setInt(3, semester);
                ps.executeUpdate();
                return "SUCCESS: Semester " + semester + " total fee updated to Rs. " + totalFee + ".";
            } finally {
                closeStatement(ps);
                DatabaseConnection.closeConnection(conn);
            }
        } else {
            String insertSql = "INSERT INTO fees (student_id, semester, total_fee, paid_amount) VALUES (?, ?, ?, 0)";
            Connection conn = null;
            PreparedStatement ps = null;
            try {
                conn = DatabaseConnection.connect();
                ps = conn.prepareStatement(insertSql);
                ps.setInt(1, studentId);
                ps.setInt(2, semester);
                ps.setInt(3, totalFee);
                ps.executeUpdate();
                return "SUCCESS: Semester " + semester + " total fee set to Rs. " + totalFee + ".";
            } finally {
                closeStatement(ps);
                DatabaseConnection.closeConnection(conn);
            }
        }
    }

    public boolean recordPayment(int studentId, int semester, int paymentAmount) throws SQLException {
        String sql = "UPDATE fees SET paid_amount = paid_amount + ? " +
                     "WHERE student_id = ? AND semester = ? AND (paid_amount + ?) <= total_fee";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, paymentAmount);
            ps.setInt(2, studentId);
            ps.setInt(3, semester);
            ps.setInt(4, paymentAmount);
            int rows = ps.executeUpdate();
            return rows > 0;
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public int[] getFeeDetails(int studentId, int semester) throws SQLException {
        String sql = "SELECT total_fee, paid_amount FROM fees WHERE student_id = ? AND semester = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new int[]{rs.getInt("total_fee"), rs.getInt("paid_amount")};
            }
            return null;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }
}

// =============================================================================
// Original UI Theme & Styling
// =============================================================================

/**
 * Shared colors, fonts, and simple Swing component styling helpers
 * so all screens in CampusERP maintain a clean, consistent look.
 */
class UITheme {

    // Color palette: dark navy sidebar, light grey content, simple blue buttons
    public static final Color SIDEBAR_NAVY = new Color(24, 38, 66);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color HEADER_NAVY = new Color(18, 30, 54);
    public static final Color CONTENT_BG = new Color(244, 246, 249);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_GREY = new Color(215, 220, 228);

    public static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    public static final Color SECONDARY_GREY = new Color(100, 116, 139);
    public static final Color DANGER_RED = new Color(200, 50, 50);
    public static final Color SUCCESS_GREEN = new Color(22, 130, 70);

    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    // Fonts
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.BOLD, 15);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font STAT_VALUE_FONT = new Font("SansSerif", Font.BOLD, 24);
    public static final Font MONO_FONT = new Font("Monospaced", Font.PLAIN, 13);

    public static Border createCardBorder() {
        Border line = BorderFactory.createLineBorder(BORDER_GREY, 1);
        Border padding = BorderFactory.createEmptyBorder(14, 16, 14, 16);
        return BorderFactory.createCompoundBorder(line, padding);
    }

    public static JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BOLD_FONT);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return button;
    }

    public static JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BOLD_FONT);
        button.setBackground(SIDEBAR_NAVY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        return button;
    }

    public static JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT_DARK);
        return label;
    }
}

// =============================================================================
// Original ERPFrame (Main Shell)
// =============================================================================

class ERPFrame extends JFrame implements ActionListener {

    public static final String SCREEN_DASHBOARD = "DASHBOARD";
    public static final String SCREEN_STUDENTS = "STUDENTS";
    public static final String SCREEN_ATTENDANCE = "ATTENDANCE";
    public static final String SCREEN_RESULTS = "RESULTS";
    public static final String SCREEN_FEES = "FEES";

    private static final String VIEW_LOGIN = "VIEW_LOGIN";
    private static final String VIEW_MAIN = "VIEW_MAIN";

    private ERPDatabase db;

    private CardLayout rootLayout;
    private JPanel rootPanel;

    private CardLayout contentLayout;
    private JPanel contentPanel;

    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    private StudentPanel studentPanel;
    private AttendancePanel attendancePanel;
    private ResultPanel resultPanel;
    private FeePanel feePanel;

    private JButton btnNavDashboard;
    private JButton btnNavStudents;
    private JButton btnNavAttendance;
    private JButton btnNavResults;
    private JButton btnNavFees;
    private JButton btnNavLogout;

    public ERPFrame() {
        db = new ERPDatabase();
        initFrame();
    }

    private void initFrame() {
        setTitle("CampusERP - Mini College ERP System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(920, 600));
        setLocationRelativeTo(null);

        rootLayout = new CardLayout();
        rootPanel = new JPanel(rootLayout);

        // 1. Login View
        loginPanel = new LoginPanel(this, db);
        rootPanel.add(loginPanel, VIEW_LOGIN);

        // 2. Main Administration Shell
        JPanel mainShell = new JPanel(new BorderLayout());

        // Top Header Bar
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(UITheme.HEADER_NAVY);
        headerBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblBrand = new JLabel("CampusERP  |  College Administration");
        lblBrand.setFont(UITheme.TITLE_FONT);
        lblBrand.setForeground(Color.WHITE);

        JLabel lblRole = new JLabel("Logged in as: Administrator (Demo)");
        lblRole.setFont(UITheme.LABEL_FONT);
        lblRole.setForeground(new Color(200, 214, 235));

        headerBar.add(lblBrand, BorderLayout.WEST);
        headerBar.add(lblRole, BorderLayout.EAST);
        mainShell.add(headerBar, BorderLayout.NORTH);

        // Left Dark Navy Sidebar
        JPanel sidebarWrapper = new JPanel(new BorderLayout());
        sidebarWrapper.setBackground(UITheme.SIDEBAR_NAVY);
        sidebarWrapper.setPreferredSize(new Dimension(200, 0));
        sidebarWrapper.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));

        JPanel navButtonsPanel = new JPanel(new GridLayout(6, 1, 0, 10));
        navButtonsPanel.setBackground(UITheme.SIDEBAR_NAVY);

        btnNavDashboard = UITheme.createSidebarButton("Dashboard");
        btnNavStudents = UITheme.createSidebarButton("Students");
        btnNavAttendance = UITheme.createSidebarButton("Attendance");
        btnNavResults = UITheme.createSidebarButton("Results");
        btnNavFees = UITheme.createSidebarButton("Fees");
        btnNavLogout = UITheme.createSidebarButton("Logout");

        btnNavDashboard.addActionListener(this);
        btnNavStudents.addActionListener(this);
        btnNavAttendance.addActionListener(this);
        btnNavResults.addActionListener(this);
        btnNavFees.addActionListener(this);
        btnNavLogout.addActionListener(this);

        navButtonsPanel.add(btnNavDashboard);
        navButtonsPanel.add(btnNavStudents);
        navButtonsPanel.add(btnNavAttendance);
        navButtonsPanel.add(btnNavResults);
        navButtonsPanel.add(btnNavFees);
        navButtonsPanel.add(btnNavLogout);

        sidebarWrapper.add(navButtonsPanel, BorderLayout.NORTH);
        mainShell.add(sidebarWrapper, BorderLayout.WEST);

        // Center Content Area (CardLayout)
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);

        dashboardPanel = new DashboardPanel(this, db);
        studentPanel = new StudentPanel(db);
        attendancePanel = new AttendancePanel(db);
        resultPanel = new ResultPanel(db);
        feePanel = new FeePanel(db);

        contentPanel.add(dashboardPanel, SCREEN_DASHBOARD);
        contentPanel.add(studentPanel, SCREEN_STUDENTS);
        contentPanel.add(attendancePanel, SCREEN_ATTENDANCE);
        contentPanel.add(resultPanel, SCREEN_RESULTS);
        contentPanel.add(feePanel, SCREEN_FEES);

        mainShell.add(contentPanel, BorderLayout.CENTER);
        rootPanel.add(mainShell, VIEW_MAIN);

        add(rootPanel);
        rootLayout.show(rootPanel, VIEW_LOGIN);
    }

    public void onLoginSuccess() {
        rootLayout.show(rootPanel, VIEW_MAIN);
        showScreen(SCREEN_DASHBOARD);
    }

    public void showScreen(String screenName) {
        resetSidebarColors();
        if (SCREEN_DASHBOARD.equals(screenName)) {
            btnNavDashboard.setBackground(UITheme.SIDEBAR_ACTIVE);
            dashboardPanel.refreshStatistics();
        } else if (SCREEN_STUDENTS.equals(screenName)) {
            btnNavStudents.setBackground(UITheme.SIDEBAR_ACTIVE);
            studentPanel.refreshData();
        } else if (SCREEN_ATTENDANCE.equals(screenName)) {
            btnNavAttendance.setBackground(UITheme.SIDEBAR_ACTIVE);
            attendancePanel.refreshData();
        } else if (SCREEN_RESULTS.equals(screenName)) {
            btnNavResults.setBackground(UITheme.SIDEBAR_ACTIVE);
            resultPanel.refreshData();
        } else if (SCREEN_FEES.equals(screenName)) {
            btnNavFees.setBackground(UITheme.SIDEBAR_ACTIVE);
            feePanel.refreshData();
        }
        contentLayout.show(contentPanel, screenName);
    }

    private void resetSidebarColors() {
        btnNavDashboard.setBackground(UITheme.SIDEBAR_NAVY);
        btnNavStudents.setBackground(UITheme.SIDEBAR_NAVY);
        btnNavAttendance.setBackground(UITheme.SIDEBAR_NAVY);
        btnNavResults.setBackground(UITheme.SIDEBAR_NAVY);
        btnNavFees.setBackground(UITheme.SIDEBAR_NAVY);
        btnNavLogout.setBackground(UITheme.SIDEBAR_NAVY);
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == btnNavDashboard) {
            showScreen(SCREEN_DASHBOARD);
        } else if (source == btnNavStudents) {
            showScreen(SCREEN_STUDENTS);
        } else if (source == btnNavAttendance) {
            showScreen(SCREEN_ATTENDANCE);
        } else if (source == btnNavResults) {
            showScreen(SCREEN_RESULTS);
        } else if (source == btnNavFees) {
            showScreen(SCREEN_FEES);
        } else if (source == btnNavLogout) {
            loginPanel.resetLoginFields();
            rootLayout.show(rootPanel, VIEW_LOGIN);
        }
    }
}

// =============================================================================
// Original LoginPanel
// =============================================================================

class LoginPanel extends JPanel implements ActionListener {

    private static final String DEMO_USER = "admin";
    private static final String DEMO_PASS = "admin123";

    private ERPFrame mainFrame;
    private ERPDatabase db;

    private JTextField txtAdminUser;
    private JPasswordField txtAdminPass;
    private JButton btnLogin;
    private JButton btnClear;

    private JTextField txtDbHost;
    private JTextField txtDbPort;
    private JTextField txtDbName;
    private JTextField txtDbUser;
    private JPasswordField txtDbPass;
    private JButton btnTestDb;

    private JLabel lblStatus;

    public LoginPanel(ERPFrame mainFrame, ERPDatabase db) {
        this.mainFrame = mainFrame;
        this.db = db;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        // Top Title Banner
        JPanel banner = new JPanel(new GridLayout(2, 1, 4, 4));
        banner.setBackground(UITheme.HEADER_NAVY);
        banner.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel lblTitle = new JLabel("CampusERP - Mini College ERP System", SwingConstants.CENTER);
        lblTitle.setFont(UITheme.TITLE_FONT);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Administrator Login & Local PostgreSQL Connection", SwingConstants.CENTER);
        lblSub.setFont(UITheme.LABEL_FONT);
        lblSub.setForeground(new Color(200, 214, 235));

        banner.add(lblTitle);
        banner.add(lblSub);
        add(banner, BorderLayout.NORTH);

        // Center Cards Container (Login Card + DB Connection Card)
        JPanel centerContainer = new JPanel(new GridLayout(1, 2, 20, 0));
        centerContainer.setBackground(UITheme.CONTENT_BG);

        // 1. Admin Login Card
        JPanel loginCard = new JPanel(new BorderLayout(10, 12));
        loginCard.setBackground(UITheme.CARD_BG);
        loginCard.setBorder(UITheme.createCardBorder());

        JLabel lblLoginHeader = new JLabel("Administrator Login (Demo)");
        lblLoginHeader.setFont(UITheme.SUBTITLE_FONT);
        lblLoginHeader.setForeground(UITheme.TEXT_DARK);
        loginCard.add(lblLoginHeader, BorderLayout.NORTH);

        JPanel loginForm = new JPanel(new GridLayout(3, 2, 10, 12));
        loginForm.setBackground(UITheme.CARD_BG);

        JLabel lblUser = new JLabel("Admin Username:");
        lblUser.setFont(UITheme.LABEL_FONT);
        txtAdminUser = new JTextField("admin");
        txtAdminUser.setFont(UITheme.LABEL_FONT);

        JLabel lblPass = new JLabel("Admin Password:");
        lblPass.setFont(UITheme.LABEL_FONT);
        txtAdminPass = new JPasswordField("admin123");
        txtAdminPass.setFont(UITheme.LABEL_FONT);

        JLabel lblHintTitle = new JLabel("Demo Credentials:");
        lblHintTitle.setFont(UITheme.LABEL_FONT);
        lblHintTitle.setForeground(UITheme.TEXT_MUTED);

        JLabel lblHintValue = new JLabel("admin / admin123");
        lblHintValue.setFont(UITheme.BOLD_FONT);
        lblHintValue.setForeground(UITheme.TEXT_MUTED);

        loginForm.add(lblUser);
        loginForm.add(txtAdminUser);
        loginForm.add(lblPass);
        loginForm.add(txtAdminPass);
        loginForm.add(lblHintTitle);
        loginForm.add(lblHintValue);
        loginCard.add(loginForm, BorderLayout.CENTER);

        JPanel loginButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        loginButtons.setBackground(UITheme.CARD_BG);
        btnClear = UITheme.createButton("Clear", UITheme.SECONDARY_GREY);
        btnLogin = UITheme.createButton("Login", UITheme.PRIMARY_BLUE);
        btnClear.addActionListener(this);
        btnLogin.addActionListener(this);
        loginButtons.add(btnClear);
        loginButtons.add(btnLogin);
        loginCard.add(loginButtons, BorderLayout.SOUTH);

        // 2. PostgreSQL Connection Settings Card
        JPanel dbCard = new JPanel(new BorderLayout(10, 12));
        dbCard.setBackground(UITheme.CARD_BG);
        dbCard.setBorder(UITheme.createCardBorder());

        JLabel lblDbHeader = new JLabel("PostgreSQL Session Settings");
        lblDbHeader.setFont(UITheme.SUBTITLE_FONT);
        lblDbHeader.setForeground(UITheme.TEXT_DARK);
        dbCard.add(lblDbHeader, BorderLayout.NORTH);

        JPanel dbForm = new JPanel(new GridLayout(5, 2, 10, 8));
        dbForm.setBackground(UITheme.CARD_BG);

        txtDbHost = new JTextField("localhost");
        txtDbPort = new JTextField("5432");
        txtDbName = new JTextField("campus_erp");
        txtDbUser = new JTextField("postgres");
        txtDbPass = new JPasswordField("Atulx8@69");

        dbForm.add(new JLabel("Host:"));
        dbForm.add(txtDbHost);
        dbForm.add(new JLabel("Port:"));
        dbForm.add(txtDbPort);
        dbForm.add(new JLabel("Database:"));
        dbForm.add(txtDbName);
        dbForm.add(new JLabel("DB Username:"));
        dbForm.add(txtDbUser);
        dbForm.add(new JLabel("DB Password:"));
        dbForm.add(txtDbPass);
        dbCard.add(dbForm, BorderLayout.CENTER);

        JPanel dbButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        dbButtons.setBackground(UITheme.CARD_BG);
        btnTestDb = UITheme.createButton("Test DB Connection", UITheme.SECONDARY_GREY);
        btnTestDb.addActionListener(this);
        dbButtons.add(btnTestDb);
        dbCard.add(dbButtons, BorderLayout.SOUTH);

        centerContainer.add(loginCard);
        centerContainer.add(dbCard);
        add(centerContainer, BorderLayout.CENTER);

        // Bottom Status Bar
        lblStatus = new JLabel("Enter your PostgreSQL credentials and demo admin login to begin.", SwingConstants.CENTER);
        lblStatus.setFont(UITheme.BOLD_FONT);
        lblStatus.setForeground(UITheme.TEXT_DARK);
        add(lblStatus, BorderLayout.SOUTH);
    }

    private boolean applyDbSettings() {
        String host = txtDbHost.getText().trim();
        String port = txtDbPort.getText().trim();
        String dbName = txtDbName.getText().trim();
        String dbUser = txtDbUser.getText().trim();
        String dbPass = new String(txtDbPass.getPassword());

        if (host.isEmpty() || port.isEmpty() || dbName.isEmpty() || dbUser.isEmpty()) {
            showStatus("Please fill in PostgreSQL Host, Port, Database, and DB Username.", UITheme.DANGER_RED);
            return false;
        }
        DatabaseConnection.configure(host, port, dbName, dbUser, dbPass);
        return true;
    }

    private void showStatus(String message, Color color) {
        lblStatus.setText(message);
        lblStatus.setForeground(color);
    }

    public void resetLoginFields() {
        txtAdminUser.setText("admin");
        txtAdminPass.setText("admin123");
        showStatus("Logged out. Please log in again.", UITheme.TEXT_DARK);
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == btnClear) {
            txtAdminUser.setText("");
            txtAdminPass.setText("");
            showStatus("Login fields cleared.", UITheme.TEXT_MUTED);
        } else if (source == btnTestDb) {
            if (!applyDbSettings()) {
                return;
            }
            try {
                if (db.testConnection()) {
                    showStatus("SUCCESS: Connected to PostgreSQL (" + DatabaseConnection.getJdbcUrl() + ").",
                               UITheme.SUCCESS_GREEN);
                }
            } catch (SQLException ex) {
                showStatus("DB Connection Failed: " + ex.getMessage(), UITheme.DANGER_RED);
            }
        } else if (source == btnLogin) {
            String enteredUser = txtAdminUser.getText().trim();
            String enteredPass = new String(txtAdminPass.getPassword());

            if (enteredUser.isEmpty() || enteredPass.isEmpty()) {
                showStatus("Please enter both admin username and password.", UITheme.DANGER_RED);
                return;
            }

            if (!enteredUser.equals(DEMO_USER) || !enteredPass.equals(DEMO_PASS)) {
                showStatus("Invalid admin credentials. Please check username and password.", UITheme.DANGER_RED);
                return;
            }

            if (!applyDbSettings()) {
                return;
            }

            try {
                if (db.testConnection()) {
                    showStatus("Login successful!", UITheme.SUCCESS_GREEN);
                    mainFrame.onLoginSuccess();
                }
            } catch (SQLException ex) {
                showStatus("Admin login valid, but PostgreSQL connection failed: " + ex.getMessage(),
                           UITheme.DANGER_RED);
            }
        }
    }
}

// =============================================================================
// Original DashboardPanel
// =============================================================================

class DashboardPanel extends JPanel implements ActionListener {

    private ERPFrame mainFrame;
    private ERPDatabase db;

    private JLabel lblTotalStudentsValue;
    private JLabel lblAttendanceValue;
    private JLabel lblFeesCollectedValue;
    private JLabel lblPendingFeesValue;
    private JLabel lblStatus;

    private JButton btnRefresh;
    private JButton btnGoStudents;
    private JButton btnGoAttendance;
    private JButton btnGoResults;
    private JButton btnGoFees;

    public DashboardPanel(ERPFrame mainFrame, ERPDatabase db) {
        this.mainFrame = mainFrame;
        this.db = db;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top Header + Refresh Button
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.CONTENT_BG);
        topBar.add(UITheme.createHeading("Administration Dashboard"), BorderLayout.WEST);

        btnRefresh = UITheme.createButton("Refresh Statistics", UITheme.PRIMARY_BLUE);
        btnRefresh.addActionListener(this);
        topBar.add(btnRefresh, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Center: 4 Summary Cards + Quick Navigation
        JPanel centerPanel = new JPanel(new BorderLayout(16, 20));
        centerPanel.setBackground(UITheme.CONTENT_BG);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 2, 16, 16));
        cardsGrid.setBackground(UITheme.CONTENT_BG);

        lblTotalStudentsValue = new JLabel("0", SwingConstants.LEFT);
        lblAttendanceValue = new JLabel("N/A", SwingConstants.LEFT);
        lblFeesCollectedValue = new JLabel("Rs. 0", SwingConstants.LEFT);
        lblPendingFeesValue = new JLabel("Rs. 0", SwingConstants.LEFT);

        cardsGrid.add(createStatCard("Total Students", lblTotalStudentsValue, UITheme.PRIMARY_BLUE));
        cardsGrid.add(createStatCard("Overall Attendance", lblAttendanceValue, UITheme.SUCCESS_GREEN));
        cardsGrid.add(createStatCard("Total Fees Collected", lblFeesCollectedValue, new Color(15, 118, 110)));
        cardsGrid.add(createStatCard("Pending Fees", lblPendingFeesValue, UITheme.DANGER_RED));

        centerPanel.add(cardsGrid, BorderLayout.CENTER);

        // Quick Module Navigation Card
        JPanel quickNavCard = new JPanel(new BorderLayout(10, 10));
        quickNavCard.setBackground(UITheme.CARD_BG);
        quickNavCard.setBorder(UITheme.createCardBorder());

        JLabel lblQuick = new JLabel("Quick Module Navigation");
        lblQuick.setFont(UITheme.SUBTITLE_FONT);
        lblQuick.setForeground(UITheme.TEXT_DARK);
        quickNavCard.add(lblQuick, BorderLayout.NORTH);

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        navButtons.setBackground(UITheme.CARD_BG);

        btnGoStudents = UITheme.createButton("Manage Students", UITheme.PRIMARY_BLUE);
        btnGoAttendance = UITheme.createButton("Mark Attendance", UITheme.PRIMARY_BLUE);
        btnGoResults = UITheme.createButton("Exam Results", UITheme.PRIMARY_BLUE);
        btnGoFees = UITheme.createButton("Fee Management", UITheme.PRIMARY_BLUE);

        btnGoStudents.addActionListener(this);
        btnGoAttendance.addActionListener(this);
        btnGoResults.addActionListener(this);
        btnGoFees.addActionListener(this);

        navButtons.add(btnGoStudents);
        navButtons.add(btnGoAttendance);
        navButtons.add(btnGoResults);
        navButtons.add(btnGoFees);
        quickNavCard.add(navButtons, BorderLayout.CENTER);

        centerPanel.add(quickNavCard, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Status Label
        lblStatus = new JLabel("Statistics loaded from PostgreSQL.");
        lblStatus.setFont(UITheme.LABEL_FONT);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new GridLayout(2, 1, 6, 6));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(UITheme.createCardBorder());

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.SUBTITLE_FONT);
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.STAT_VALUE_FONT);
        valueLabel.setForeground(accentColor);

        card.add(lblTitle);
        card.add(valueLabel);
        return card;
    }

    public void refreshStatistics() {
        try {
            int totalStudents = db.getTotalStudents();
            String overallAttendance = db.getOverallAttendanceText();
            int feesCollected = db.getTotalFeesCollected();
            int pendingFees = db.getTotalPendingFees();

            lblTotalStudentsValue.setText(String.valueOf(totalStudents));
            lblAttendanceValue.setText(overallAttendance);
            lblFeesCollectedValue.setText("Rs. " + feesCollected);
            lblPendingFeesValue.setText("Rs. " + pendingFees);

            lblStatus.setText("Dashboard statistics refreshed from PostgreSQL.");
            lblStatus.setForeground(UITheme.SUCCESS_GREEN);
        } catch (SQLException ex) {
            lblStatus.setText("Could not load dashboard statistics: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == btnRefresh) {
            refreshStatistics();
        } else if (source == btnGoStudents) {
            mainFrame.showScreen(ERPFrame.SCREEN_STUDENTS);
        } else if (source == btnGoAttendance) {
            mainFrame.showScreen(ERPFrame.SCREEN_ATTENDANCE);
        } else if (source == btnGoResults) {
            mainFrame.showScreen(ERPFrame.SCREEN_RESULTS);
        } else if (source == btnGoFees) {
            mainFrame.showScreen(ERPFrame.SCREEN_FEES);
        }
    }
}

// =============================================================================
// Original StudentPanel
// =============================================================================

class StudentPanel extends JPanel implements ActionListener, ListSelectionListener {

    private ERPDatabase db;

    private JTextField txtStudentId;
    private JTextField txtRollNumber;
    private JTextField txtName;
    private JTextField txtDepartment;
    private JTextField txtSemester;
    private JTextField txtSearch;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnSearch;
    private JButton btnShowAll;

    private DefaultListModel<Student> listModel;
    private JList<Student> studentList;
    private JLabel lblStatus;

    public StudentPanel(ERPDatabase db) {
        this.db = db;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(UITheme.createHeading("Student Management"), BorderLayout.NORTH);

        // Main Split: Left Form Card + Right List/Search Card
        JPanel mainArea = new JPanel(new GridLayout(1, 2, 16, 0));
        mainArea.setBackground(UITheme.CONTENT_BG);

        // Left: Student Details Form
        JPanel formCard = new JPanel(new BorderLayout(10, 12));
        formCard.setBackground(UITheme.CARD_BG);
        formCard.setBorder(UITheme.createCardBorder());

        JLabel lblFormTitle = new JLabel("Student Details");
        lblFormTitle.setFont(UITheme.SUBTITLE_FONT);
        formCard.add(lblFormTitle, BorderLayout.NORTH);

        JPanel fieldsGrid = new JPanel(new GridLayout(5, 2, 10, 12));
        fieldsGrid.setBackground(UITheme.CARD_BG);

        txtStudentId = new JTextField();
        txtStudentId.setEditable(false);
        txtStudentId.setBackground(UITheme.CONTENT_BG);
        txtRollNumber = new JTextField();
        txtName = new JTextField();
        txtDepartment = new JTextField();
        txtSemester = new JTextField();

        fieldsGrid.add(new JLabel("Student ID (Auto):"));
        fieldsGrid.add(txtStudentId);
        fieldsGrid.add(new JLabel("Roll Number:"));
        fieldsGrid.add(txtRollNumber);
        fieldsGrid.add(new JLabel("Full Name:"));
        fieldsGrid.add(txtName);
        fieldsGrid.add(new JLabel("Department (e.g. CSE):"));
        fieldsGrid.add(txtDepartment);
        fieldsGrid.add(new JLabel("Semester (1-8):"));
        fieldsGrid.add(txtSemester);
        formCard.add(fieldsGrid, BorderLayout.CENTER);

        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formButtons.setBackground(UITheme.CARD_BG);
        btnAdd = UITheme.createButton("Add", UITheme.PRIMARY_BLUE);
        btnUpdate = UITheme.createButton("Update", UITheme.SUCCESS_GREEN);
        btnDelete = UITheme.createButton("Delete", UITheme.DANGER_RED);
        btnClear = UITheme.createButton("Clear", UITheme.SECONDARY_GREY);

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);

        formButtons.add(btnAdd);
        formButtons.add(btnUpdate);
        formButtons.add(btnDelete);
        formButtons.add(btnClear);
        formCard.add(formButtons, BorderLayout.SOUTH);

        // Right: Search & Student List
        JPanel listCard = new JPanel(new BorderLayout(10, 10));
        listCard.setBackground(UITheme.CARD_BG);
        listCard.setBorder(UITheme.createCardBorder());

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBackground(UITheme.CARD_BG);
        txtSearch = new JTextField();
        btnSearch = UITheme.createButton("Search", UITheme.PRIMARY_BLUE);
        btnShowAll = UITheme.createButton("Show All", UITheme.SECONDARY_GREY);
        btnSearch.addActionListener(this);
        btnShowAll.addActionListener(this);

        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBtns.setBackground(UITheme.CARD_BG);
        searchBtns.add(btnSearch);
        searchBtns.add(btnShowAll);

        searchBar.add(new JLabel("Search Roll/Name: "), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(searchBtns, BorderLayout.EAST);
        listCard.add(searchBar, BorderLayout.NORTH);

        listModel = new DefaultListModel<Student>();
        studentList = new JList<Student>(listModel);
        studentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentList.setFont(UITheme.LABEL_FONT);
        studentList.addListSelectionListener(this);
        listCard.add(new JScrollPane(studentList), BorderLayout.CENTER);

        mainArea.add(formCard);
        mainArea.add(listCard);
        add(mainArea, BorderLayout.CENTER);

        lblStatus = new JLabel("Select a student from the list to edit or delete, or fill in details to add.");
        lblStatus.setFont(UITheme.BOLD_FONT);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    public void refreshData() {
        loadStudentList(null);
    }

    private void loadStudentList(String keyword) {
        listModel.clear();
        try {
            ArrayList<Student> students;
            if (keyword == null || keyword.trim().isEmpty()) {
                students = db.getAllStudents();
            } else {
                students = db.searchStudents(keyword);
            }
            for (int i = 0; i < students.size(); i++) {
                listModel.addElement(students.get(i));
            }
            lblStatus.setText("Loaded " + students.size() + " student(s) from database.");
            lblStatus.setForeground(UITheme.SUCCESS_GREEN);
        } catch (SQLException ex) {
            lblStatus.setText("Failed to load students: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
        }
    }

    private void clearForm() {
        txtStudentId.setText("");
        txtRollNumber.setText("");
        txtName.setText("");
        txtDepartment.setText("");
        txtSemester.setText("");
        studentList.clearSelection();
    }

    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            Student selected = studentList.getSelectedValue();
            if (selected != null) {
                txtStudentId.setText(String.valueOf(selected.getStudentId()));
                txtRollNumber.setText(selected.getRollNumber());
                txtName.setText(selected.getName());
                txtDepartment.setText(selected.getDepartment());
                txtSemester.setText(String.valueOf(selected.getSemester()));
                lblStatus.setText("Selected student: " + selected.getName());
                lblStatus.setForeground(UITheme.TEXT_DARK);
            }
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == btnClear) {
            clearForm();
            lblStatus.setText("Form cleared.");
            lblStatus.setForeground(UITheme.TEXT_MUTED);
        } else if (source == btnSearch) {
            loadStudentList(txtSearch.getText().trim());
        } else if (source == btnShowAll) {
            txtSearch.setText("");
            loadStudentList(null);
        } else if (source == btnAdd) {
            String roll = txtRollNumber.getText().trim();
            String name = txtName.getText().trim();
            String dept = txtDepartment.getText().trim();
            String semStr = txtSemester.getText().trim();

            if (roll.isEmpty() || name.isEmpty() || dept.isEmpty() || semStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields (Roll Number, Name, Department, Semester).",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int sem;
            try {
                sem = Integer.parseInt(semStr);
                if (sem < 1 || sem > 8) {
                    JOptionPane.showMessageDialog(this, "Semester must be a number between 1 and 8.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Semester must be a valid integer.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Student newStudent = new Student(0, roll, name, dept, sem);
            try {
                db.addStudent(newStudent);
                lblStatus.setText("Student added: " + name);
                lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                clearForm();
                loadStudentList(null);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Failed to add student: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (source == btnUpdate) {
            String idStr = txtStudentId.getText().trim();
            if (idStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a student from the list to update.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String roll = txtRollNumber.getText().trim();
            String name = txtName.getText().trim();
            String dept = txtDepartment.getText().trim();
            String semStr = txtSemester.getText().trim();

            if (roll.isEmpty() || name.isEmpty() || dept.isEmpty() || semStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be blank.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int sem;
            try {
                sem = Integer.parseInt(semStr);
                if (sem < 1 || sem > 8) {
                    JOptionPane.showMessageDialog(this, "Semester must be between 1 and 8.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Semester must be a valid integer.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Student updatedStudent = new Student(Integer.parseInt(idStr), roll, name, dept, sem);
            try {
                boolean ok = db.updateStudent(updatedStudent);
                if (ok) {
                    lblStatus.setText("Student updated: " + name);
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                    loadStudentList(null);
                } else {
                    lblStatus.setText("Student record not found to update.");
                    lblStatus.setForeground(UITheme.DANGER_RED);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Failed to update student: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (source == btnDelete) {
            String idStr = txtStudentId.getText().trim();
            if (idStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a student from the list to delete.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int studentId = Integer.parseInt(idStr);
            try {
                if (db.hasDependentRecords(studentId)) {
                    JOptionPane.showMessageDialog(this,
                            "Cannot delete this student because attendance, result, or fee records exist for them.\n" +
                            "This protects referential integrity (foreign key ON DELETE RESTRICT).",
                            "Delete Blocked", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int choice = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete student: " + txtName.getText() + "?",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    db.deleteStudent(studentId);
                    lblStatus.setText("Student deleted successfully.");
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                    clearForm();
                    loadStudentList(null);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Failed to delete student: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// =============================================================================
// Original AttendancePanel
// =============================================================================

class AttendancePanel extends JPanel implements ActionListener {

    private ERPDatabase db;

    private JComboBox<Student> cmbStudents;
    private JTextField txtDate;
    private JRadioButton rbPresent;
    private JRadioButton rbAbsent;
    private ButtonGroup statusGroup;

    private JButton btnMark;
    private JButton btnUpdate;
    private JButton btnViewHistory;
    private JButton btnClear;

    private JLabel lblPercentage;
    private JTextArea txtHistory;
    private JLabel lblStatus;

    public AttendancePanel(ERPDatabase db) {
        this.db = db;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(UITheme.createHeading("Attendance Management"), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(14, 14));
        centerPanel.setBackground(UITheme.CONTENT_BG);

        // Top Form Card
        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBackground(UITheme.CARD_BG);
        formCard.setBorder(UITheme.createCardBorder());

        JPanel fieldsGrid = new JPanel(new GridLayout(3, 2, 10, 10));
        fieldsGrid.setBackground(UITheme.CARD_BG);

        cmbStudents = new JComboBox<Student>();
        cmbStudents.setFont(UITheme.LABEL_FONT);
        cmbStudents.addActionListener(this);

        txtDate = new JTextField(new Date(System.currentTimeMillis()).toString());
        txtDate.setFont(UITheme.LABEL_FONT);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        radioPanel.setBackground(UITheme.CARD_BG);
        rbPresent = new JRadioButton("Present", true);
        rbAbsent = new JRadioButton("Absent", false);
        rbPresent.setBackground(UITheme.CARD_BG);
        rbAbsent.setBackground(UITheme.CARD_BG);
        statusGroup = new ButtonGroup();
        statusGroup.add(rbPresent);
        statusGroup.add(rbAbsent);
        radioPanel.add(rbPresent);
        radioPanel.add(rbAbsent);

        fieldsGrid.add(new JLabel("Select Student:"));
        fieldsGrid.add(cmbStudents);
        fieldsGrid.add(new JLabel("Date (YYYY-MM-DD):"));
        fieldsGrid.add(txtDate);
        fieldsGrid.add(new JLabel("Attendance Status:"));
        fieldsGrid.add(radioPanel);

        formCard.add(fieldsGrid, BorderLayout.CENTER);

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        buttonsRow.setBackground(UITheme.CARD_BG);
        btnMark = UITheme.createButton("Mark Attendance", UITheme.PRIMARY_BLUE);
        btnUpdate = UITheme.createButton("Update Attendance", UITheme.SUCCESS_GREEN);
        btnViewHistory = UITheme.createButton("View History & %", UITheme.SECONDARY_GREY);
        btnClear = UITheme.createButton("Clear", UITheme.SECONDARY_GREY);

        btnMark.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnViewHistory.addActionListener(this);
        btnClear.addActionListener(this);

        buttonsRow.add(btnMark);
        buttonsRow.add(btnUpdate);
        buttonsRow.add(btnViewHistory);
        buttonsRow.add(btnClear);
        formCard.add(buttonsRow, BorderLayout.SOUTH);

        centerPanel.add(formCard, BorderLayout.NORTH);

        // History Card
        JPanel historyCard = new JPanel(new BorderLayout(10, 10));
        historyCard.setBackground(UITheme.CARD_BG);
        historyCard.setBorder(UITheme.createCardBorder());

        lblPercentage = new JLabel("Attendance Percentage: N/A");
        lblPercentage.setFont(UITheme.SUBTITLE_FONT);
        lblPercentage.setForeground(UITheme.PRIMARY_BLUE);
        historyCard.add(lblPercentage, BorderLayout.NORTH);

        txtHistory = new JTextArea();
        txtHistory.setEditable(false);
        txtHistory.setFont(UITheme.MONO_FONT);
        historyCard.add(new JScrollPane(txtHistory), BorderLayout.CENTER);

        centerPanel.add(historyCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        lblStatus = new JLabel("Select a student and date to mark or view attendance.");
        lblStatus.setFont(UITheme.BOLD_FONT);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    public void refreshData() {
        cmbStudents.removeActionListener(this);
        cmbStudents.removeAllItems();
        try {
            ArrayList<Student> students = db.getAllStudents();
            for (int i = 0; i < students.size(); i++) {
                cmbStudents.addItem(students.get(i));
            }
            if (students.size() > 0) {
                loadHistory();
            } else {
                txtHistory.setText("No students found in database.");
            }
        } catch (SQLException ex) {
            lblStatus.setText("Error loading students: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
        } finally {
            cmbStudents.addActionListener(this);
        }
    }

    private void loadHistory() {
        Student selected = (Student) cmbStudents.getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            String pct = db.getStudentAttendancePercentage(selected.getStudentId());
            lblPercentage.setText("Attendance Percentage: " + pct);

            ArrayList<String> history = db.getAttendanceHistory(selected.getStudentId());
            StringBuilder sb = new StringBuilder();
            sb.append("Attendance history for ").append(selected.getName()).append(":\n");
            sb.append("----------------------------------------------------------\n");
            if (history.isEmpty()) {
                sb.append("No records marked yet.");
            } else {
                for (int i = 0; i < history.size(); i++) {
                    sb.append(history.get(i)).append("\n");
                }
            }
            txtHistory.setText(sb.toString());
        } catch (SQLException ex) {
            lblStatus.setText("Error loading attendance history: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == cmbStudents || source == btnViewHistory) {
            loadHistory();
        } else if (source == btnClear) {
            txtHistory.setText("");
            lblPercentage.setText("Attendance Percentage: N/A");
            lblStatus.setText("History cleared.");
            lblStatus.setForeground(UITheme.TEXT_MUTED);
        } else if (source == btnMark || source == btnUpdate) {
            Student selected = (Student) cmbStudents.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a student.", "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String dateStr = txtDate.getText().trim();
            Date attendanceDate;
            try {
                attendanceDate = Date.valueOf(dateStr);
            } catch (IllegalArgumentException iae) {
                JOptionPane.showMessageDialog(this, "Date must be in format YYYY-MM-DD (e.g. 2026-11-29).",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String status = rbPresent.isSelected() ? "Present" : "Absent";

            try {
                if (source == btnMark) {
                    db.markAttendance(selected.getStudentId(), attendanceDate, status);
                    lblStatus.setText("Marked " + status + " for " + selected.getName() + " on " + dateStr);
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                } else {
                    boolean ok = db.updateAttendance(selected.getStudentId(), attendanceDate, status);
                    if (ok) {
                        lblStatus.setText("Updated attendance to " + status + " for " + selected.getName() + " on " + dateStr);
                        lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                    } else {
                        lblStatus.setText("No existing record found for " + dateStr + " to update. Use Mark Attendance instead.");
                        lblStatus.setForeground(UITheme.DANGER_RED);
                    }
                }
                loadHistory();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not save attendance: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// =============================================================================
// Original ResultPanel
// =============================================================================

class ResultPanel extends JPanel implements ActionListener {

    private ERPDatabase db;

    private JComboBox<Student> cmbStudents;
    private JTextField txtSemester;
    private JTextField txtSubject;
    private JTextField txtMarks;

    private JButton btnAddMarks;
    private JButton btnUpdateMarks;
    private JButton btnViewResults;
    private JButton btnClear;

    private JTextArea txtReport;
    private JLabel lblStatus;

    public ResultPanel(ERPDatabase db) {
        this.db = db;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(UITheme.createHeading("Examination & Results"), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(14, 14));
        centerPanel.setBackground(UITheme.CONTENT_BG);

        // Top Form Card
        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBackground(UITheme.CARD_BG);
        formCard.setBorder(UITheme.createCardBorder());

        JPanel fieldsGrid = new JPanel(new GridLayout(4, 2, 10, 10));
        fieldsGrid.setBackground(UITheme.CARD_BG);

        cmbStudents = new JComboBox<Student>();
        cmbStudents.setFont(UITheme.LABEL_FONT);
        cmbStudents.addActionListener(this);

        txtSemester = new JTextField();
        txtSubject = new JTextField();
        txtMarks = new JTextField();

        fieldsGrid.add(new JLabel("Select Student:"));
        fieldsGrid.add(cmbStudents);
        fieldsGrid.add(new JLabel("Semester (1-8):"));
        fieldsGrid.add(txtSemester);
        fieldsGrid.add(new JLabel("Subject Name:"));
        fieldsGrid.add(txtSubject);
        fieldsGrid.add(new JLabel("Marks (0-100):"));
        fieldsGrid.add(txtMarks);
        formCard.add(fieldsGrid, BorderLayout.CENTER);

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        buttonsRow.setBackground(UITheme.CARD_BG);
        btnAddMarks = UITheme.createButton("Save Marks", UITheme.PRIMARY_BLUE);
        btnUpdateMarks = UITheme.createButton("Update Marks", UITheme.SUCCESS_GREEN);
        btnViewResults = UITheme.createButton("View Results", UITheme.SECONDARY_GREY);
        btnClear = UITheme.createButton("Clear", UITheme.SECONDARY_GREY);

        btnAddMarks.addActionListener(this);
        btnUpdateMarks.addActionListener(this);
        btnViewResults.addActionListener(this);
        btnClear.addActionListener(this);

        buttonsRow.add(btnAddMarks);
        buttonsRow.add(btnUpdateMarks);
        buttonsRow.add(btnViewResults);
        buttonsRow.add(btnClear);
        formCard.add(buttonsRow, BorderLayout.SOUTH);

        centerPanel.add(formCard, BorderLayout.NORTH);

        // Report Card
        JPanel reportCard = new JPanel(new BorderLayout(8, 8));
        reportCard.setBackground(UITheme.CARD_BG);
        reportCard.setBorder(UITheme.createCardBorder());

        JLabel lblReportTitle = new JLabel("Semester Result Sheet (90+: A+, 80-89: A, 70-79: B, 60-69: C, 40-59: D, <40: F)");
        lblReportTitle.setFont(UITheme.BOLD_FONT);
        lblReportTitle.setForeground(UITheme.TEXT_DARK);
        reportCard.add(lblReportTitle, BorderLayout.NORTH);

        txtReport = new JTextArea();
        txtReport.setEditable(false);
        txtReport.setFont(UITheme.MONO_FONT);
        reportCard.add(new JScrollPane(txtReport), BorderLayout.CENTER);

        centerPanel.add(reportCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        lblStatus = new JLabel("Select a student and semester to manage or view marks.");
        lblStatus.setFont(UITheme.BOLD_FONT);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    public void refreshData() {
        cmbStudents.removeActionListener(this);
        cmbStudents.removeAllItems();
        try {
            ArrayList<Student> students = db.getAllStudents();
            for (int i = 0; i < students.size(); i++) {
                cmbStudents.addItem(students.get(i));
            }
            if (students.size() > 0) {
                Student first = (Student) cmbStudents.getSelectedItem();
                txtSemester.setText(String.valueOf(first.getSemester()));
                loadReport();
            } else {
                txtReport.setText("No students found in database.");
            }
        } catch (SQLException ex) {
            lblStatus.setText("Error loading students: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
        } finally {
            cmbStudents.addActionListener(this);
        }
    }

    private void loadReport() {
        Student selected = (Student) cmbStudents.getSelectedItem();
        if (selected == null) {
            return;
        }

        String semStr = txtSemester.getText().trim();
        int sem;
        try {
            sem = Integer.parseInt(semStr);
        } catch (NumberFormatException nfe) {
            txtReport.setText("Please enter a valid semester number (1-8).");
            return;
        }

        try {
            String summary = db.getResultsSummary(selected.getStudentId(), sem);
            StringBuilder sb = new StringBuilder();
            sb.append("Results for ").append(selected.getName())
              .append(" (Roll: ").append(selected.getRollNumber())
              .append(", Department: ").append(selected.getDepartment())
              .append(", Semester: ").append(sem).append("):\n\n");
            sb.append(summary);
            txtReport.setText(sb.toString());
        } catch (SQLException ex) {
            txtReport.setText("Error loading results: " + ex.getMessage());
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == cmbStudents) {
            Student selected = (Student) cmbStudents.getSelectedItem();
            if (selected != null) {
                txtSemester.setText(String.valueOf(selected.getSemester()));
                loadReport();
            }
        } else if (source == btnViewResults) {
            loadReport();
        } else if (source == btnClear) {
            txtSubject.setText("");
            txtMarks.setText("");
            txtReport.setText("");
            lblStatus.setText("Fields cleared.");
            lblStatus.setForeground(UITheme.TEXT_MUTED);
        } else if (source == btnAddMarks || source == btnUpdateMarks) {
            Student selected = (Student) cmbStudents.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a student.", "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String semStr = txtSemester.getText().trim();
            String subject = txtSubject.getText().trim();
            String marksStr = txtMarks.getText().trim();

            if (semStr.isEmpty() || subject.isEmpty() || marksStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in Semester, Subject, and Marks.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int sem;
            int marks;
            try {
                sem = Integer.parseInt(semStr);
                if (sem < 1 || sem > 8) {
                    JOptionPane.showMessageDialog(this, "Semester must be between 1 and 8.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Semester must be a valid number.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                marks = Integer.parseInt(marksStr);
                if (marks < 0 || marks > 100) {
                    JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Marks must be a valid number (0-100).",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                if (source == btnAddMarks) {
                    db.addResult(selected.getStudentId(), sem, subject, marks);
                    lblStatus.setText("Marks saved for " + subject + " (" + marks + ")");
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                } else {
                    boolean ok = db.updateResult(selected.getStudentId(), sem, subject, marks);
                    if (ok) {
                        lblStatus.setText("Marks updated for " + subject + " to " + marks);
                        lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                    } else {
                        lblStatus.setText("No existing result found for subject '" + subject + "' in semester " + sem + ". Use Save Marks instead.");
                        lblStatus.setForeground(UITheme.DANGER_RED);
                    }
                }
                loadReport();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not save result: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// =============================================================================
// Original FeePanel
// =============================================================================

class FeePanel extends JPanel implements ActionListener {

    private ERPDatabase db;

    private JComboBox<Student> cmbStudents;
    private JTextField txtSemester;
    private JTextField txtTotalFee;
    private JTextField txtPaymentAmount;

    private JButton btnSetFee;
    private JButton btnRecordPayment;
    private JButton btnViewFee;
    private JButton btnClear;

    private JLabel lblSummaryTotal;
    private JLabel lblSummaryPaid;
    private JLabel lblSummaryPending;
    private JTextArea txtReceipt;
    private JLabel lblStatus;

    public FeePanel(ERPDatabase db) {
        this.db = db;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(UITheme.createHeading("Fee Management (Simulated)"), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(14, 14));
        centerPanel.setBackground(UITheme.CONTENT_BG);

        // Top Form Card
        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBackground(UITheme.CARD_BG);
        formCard.setBorder(UITheme.createCardBorder());

        JPanel fieldsGrid = new JPanel(new GridLayout(4, 2, 10, 10));
        fieldsGrid.setBackground(UITheme.CARD_BG);

        cmbStudents = new JComboBox<Student>();
        cmbStudents.setFont(UITheme.LABEL_FONT);
        cmbStudents.addActionListener(this);

        txtSemester = new JTextField();
        txtTotalFee = new JTextField();
        txtPaymentAmount = new JTextField();

        fieldsGrid.add(new JLabel("Select Student:"));
        fieldsGrid.add(cmbStudents);
        fieldsGrid.add(new JLabel("Semester (1-8):"));
        fieldsGrid.add(txtSemester);
        fieldsGrid.add(new JLabel("Total Semester Fee (Rs.):"));
        fieldsGrid.add(txtTotalFee);
        fieldsGrid.add(new JLabel("New Payment Amount (Rs.):"));
        fieldsGrid.add(txtPaymentAmount);
        formCard.add(fieldsGrid, BorderLayout.CENTER);

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        buttonsRow.setBackground(UITheme.CARD_BG);
        btnSetFee = UITheme.createButton("Set Total Fee", UITheme.PRIMARY_BLUE);
        btnRecordPayment = UITheme.createButton("Record Payment", UITheme.SUCCESS_GREEN);
        btnViewFee = UITheme.createButton("View Fee Status", UITheme.SECONDARY_GREY);
        btnClear = UITheme.createButton("Clear", UITheme.SECONDARY_GREY);

        btnSetFee.addActionListener(this);
        btnRecordPayment.addActionListener(this);
        btnViewFee.addActionListener(this);
        btnClear.addActionListener(this);

        buttonsRow.add(btnSetFee);
        buttonsRow.add(btnRecordPayment);
        buttonsRow.add(btnViewFee);
        buttonsRow.add(btnClear);
        formCard.add(buttonsRow, BorderLayout.SOUTH);

        centerPanel.add(formCard, BorderLayout.NORTH);

        // Bottom Card: Balance Summary + Receipt Area
        JPanel receiptCard = new JPanel(new BorderLayout(10, 10));
        receiptCard.setBackground(UITheme.CARD_BG);
        receiptCard.setBorder(UITheme.createCardBorder());

        JPanel summaryBar = new JPanel(new GridLayout(1, 3, 12, 0));
        summaryBar.setBackground(UITheme.CARD_BG);

        lblSummaryTotal = new JLabel("Total Fee: Rs. 0");
        lblSummaryPaid = new JLabel("Paid: Rs. 0");
        lblSummaryPending = new JLabel("Pending: Rs. 0");

        lblSummaryTotal.setFont(UITheme.SUBTITLE_FONT);
        lblSummaryPaid.setFont(UITheme.SUBTITLE_FONT);
        lblSummaryPending.setFont(UITheme.SUBTITLE_FONT);

        lblSummaryTotal.setForeground(UITheme.TEXT_DARK);
        lblSummaryPaid.setForeground(UITheme.SUCCESS_GREEN);
        lblSummaryPending.setForeground(UITheme.DANGER_RED);

        summaryBar.add(lblSummaryTotal);
        summaryBar.add(lblSummaryPaid);
        summaryBar.add(lblSummaryPending);
        receiptCard.add(summaryBar, BorderLayout.NORTH);

        txtReceipt = new JTextArea();
        txtReceipt.setEditable(false);
        txtReceipt.setFont(UITheme.MONO_FONT);
        receiptCard.add(new JScrollPane(txtReceipt), BorderLayout.CENTER);

        centerPanel.add(receiptCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        lblStatus = new JLabel("Set semester fee or record a simulated payment.");
        lblStatus.setFont(UITheme.BOLD_FONT);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    public void refreshData() {
        cmbStudents.removeActionListener(this);
        cmbStudents.removeAllItems();
        try {
            ArrayList<Student> students = db.getAllStudents();
            for (int i = 0; i < students.size(); i++) {
                cmbStudents.addItem(students.get(i));
            }
            if (students.size() > 0) {
                Student first = (Student) cmbStudents.getSelectedItem();
                txtSemester.setText(String.valueOf(first.getSemester()));
                loadFeeStatus();
            } else {
                txtReceipt.setText("No students found in database.");
            }
        } catch (SQLException ex) {
            lblStatus.setText("Error loading students: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
        } finally {
            cmbStudents.addActionListener(this);
        }
    }

    private void loadFeeStatus() {
        Student selected = (Student) cmbStudents.getSelectedItem();
        if (selected == null) {
            return;
        }

        String semStr = txtSemester.getText().trim();
        int sem;
        try {
            sem = Integer.parseInt(semStr);
        } catch (NumberFormatException nfe) {
            txtReceipt.setText("Please enter a valid semester number (1-8).");
            return;
        }

        try {
            int[] fee = db.getFeeDetails(selected.getStudentId(), sem);
            if (fee != null) {
                int total = fee[0];
                int paid = fee[1];
                int pending = total - paid;

                lblSummaryTotal.setText("Total Fee: Rs. " + total);
                lblSummaryPaid.setText("Paid: Rs. " + paid);
                lblSummaryPending.setText("Pending: Rs. " + pending);

                txtTotalFee.setText(String.valueOf(total));

                StringBuilder sb = new StringBuilder();
                sb.append("==========================================================\n");
                sb.append("              CAMPUSERP FEE STATUS & RECEIPT              \n");
                sb.append("==========================================================\n");
                sb.append("Student:   ").append(selected.getName()).append("\n");
                sb.append("Roll No:   ").append(selected.getRollNumber()).append("\n");
                sb.append("Dept:      ").append(selected.getDepartment()).append("\n");
                sb.append("Semester:  ").append(sem).append("\n");
                sb.append("----------------------------------------------------------\n");
                sb.append("Total Semester Fee:  Rs. ").append(total).append("\n");
                sb.append("Amount Paid:         Rs. ").append(paid).append("\n");
                sb.append("Pending Balance:     Rs. ").append(pending).append("\n");
                sb.append("----------------------------------------------------------\n");
                if (pending == 0) {
                    sb.append("Status: FULLY PAID (No outstanding dues)\n");
                } else {
                    sb.append("Status: PARTIAL PAYMENT (Pending Rs. ").append(pending).append(")\n");
                }
                sb.append("==========================================================\n");
                txtReceipt.setText(sb.toString());
            } else {
                lblSummaryTotal.setText("Total Fee: Not Set");
                lblSummaryPaid.setText("Paid: Rs. 0");
                lblSummaryPending.setText("Pending: N/A");
                txtReceipt.setText("No fee record found for " + selected.getName() + " in Semester " + sem + ".\n" +
                                   "Use 'Set Total Fee' to initialize the fee for this semester.");
            }
        } catch (SQLException ex) {
            txtReceipt.setText("Error loading fee details: " + ex.getMessage());
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == cmbStudents) {
            Student selected = (Student) cmbStudents.getSelectedItem();
            if (selected != null) {
                txtSemester.setText(String.valueOf(selected.getSemester()));
                loadFeeStatus();
            }
        } else if (source == btnViewFee) {
            loadFeeStatus();
        } else if (source == btnClear) {
            txtTotalFee.setText("");
            txtPaymentAmount.setText("");
            txtReceipt.setText("");
            lblStatus.setText("Fields cleared.");
            lblStatus.setForeground(UITheme.TEXT_MUTED);
        } else if (source == btnSetFee) {
            Student selected = (Student) cmbStudents.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a student.", "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String semStr = txtSemester.getText().trim();
            String feeStr = txtTotalFee.getText().trim();

            if (semStr.isEmpty() || feeStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in Semester and Total Semester Fee.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int sem;
            int totalFee;
            try {
                sem = Integer.parseInt(semStr);
                if (sem < 1 || sem > 8) {
                    JOptionPane.showMessageDialog(this, "Semester must be between 1 and 8.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Semester must be a valid number.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                totalFee = Integer.parseInt(feeStr);
                if (totalFee < 0) {
                    JOptionPane.showMessageDialog(this, "Fee cannot be negative.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Total fee must be a valid whole number.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                String resultMsg = db.setTotalFee(selected.getStudentId(), sem, totalFee);
                lblStatus.setText(resultMsg);
                if (resultMsg.startsWith("SUCCESS")) {
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                } else {
                    lblStatus.setForeground(UITheme.DANGER_RED);
                }
                loadFeeStatus();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not set fee: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (source == btnRecordPayment) {
            Student selected = (Student) cmbStudents.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a student.", "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String semStr = txtSemester.getText().trim();
            String payStr = txtPaymentAmount.getText().trim();

            if (semStr.isEmpty() || payStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in Semester and New Payment Amount.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int sem;
            int paymentAmount;
            try {
                sem = Integer.parseInt(semStr);
                if (sem < 1 || sem > 8) {
                    JOptionPane.showMessageDialog(this, "Semester must be between 1 and 8.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Semester must be a valid number.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                paymentAmount = Integer.parseInt(payStr);
                if (paymentAmount <= 0) {
                    JOptionPane.showMessageDialog(this, "Payment amount must be greater than zero.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Payment amount must be a valid whole number.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                boolean ok = db.recordPayment(selected.getStudentId(), sem, paymentAmount);
                if (ok) {
                    lblStatus.setText("Recorded payment of Rs. " + paymentAmount + " for " + selected.getName());
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                    txtPaymentAmount.setText("");
                    loadFeeStatus();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Payment rejected: The payment amount exceeds the pending balance, or fee has not been set yet.",
                            "Payment Error", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not record payment: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
