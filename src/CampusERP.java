import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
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
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * =============================================================================
 * CampusERP — Mini College ERP System (Unified Single-File Edition)
 * =============================================================================
 * An educational desktop College ERP application built with Java Swing, JDBC,
 * and PostgreSQL. Aligned with the OOPS using Java (CS2001) syllabus.
 *
 * Concepts Demonstrated:
 * - Module 1: OOP Basics (Classes, Objects, Constructors, Encapsulation)
 * - Module 2: Inheritance (JPanel, JFrame), Interfaces (ActionListener, etc.)
 * - Module 3: Exception Handling (try-catch-finally, SQLException)
 * - Module 4: Collections Framework (ArrayList, StringBuilder)
 * - Module 5: Swing GUI (Layouts, Event Dispatch Thread) & JDBC (PreparedStatement)
 * =============================================================================
 */
public class CampusERP {

    public static void main(String[] args) {
        // Enable system font anti-aliasing
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback to default Swing Look & Feel
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                ERPFrame frame = new ERPFrame();
                frame.setVisible(true);
            }
        });
    }
}

/**
 * Secondary entry-point alias to maintain compatibility with legacy commands.
 */
class Main {
    public static void main(String[] args) {
        CampusERP.main(args);
    }
}

// =============================================================================
// SECTION 1: MODEL LAYER (Student Entity)
// =============================================================================

/**
 * Model class representing a Student record.
 * Demonstrates encapsulation with private fields, getters/setters, and toString().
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

    @Override
    public String toString() {
        return rollNumber + " - " + name + " (" + department + ", Sem " + semester + ")";
    }
}

// =============================================================================
// SECTION 2: DATABASE CONNECTION LAYER
// =============================================================================

/**
 * Centralized PostgreSQL JDBC connection manager.
 */
class DatabaseConnection {
    private static String host = "localhost";
    private static String port = "5432";
    private static String databaseName = "campus_erp";
    private static String username = "postgres";
    private static String password = "Atulx8@69";

    public static void configure(String dbHost, String dbPort, String dbName, String dbUser, String dbPassword) {
        if (dbHost != null && !dbHost.trim().isEmpty()) host = dbHost.trim();
        if (dbPort != null && !dbPort.trim().isEmpty()) port = dbPort.trim();
        if (dbName != null && !dbName.trim().isEmpty()) databaseName = dbName.trim();
        if (dbUser != null && !dbUser.trim().isEmpty()) username = dbUser.trim();
        if (dbPassword != null) password = dbPassword;
    }

    public static void setCredentials(String dbUser, String dbPassword) {
        if (dbUser != null && !dbUser.trim().isEmpty()) username = dbUser.trim();
        if (dbPassword != null) password = dbPassword;
    }

    public static String getJdbcUrl() {
        return "jdbc:postgresql://" + host + ":" + port + "/" + databaseName;
    }

    public static String getHost() { return host; }
    public static String getPort() { return port; }
    public static String getDatabaseName() { return databaseName; }
    public static String getUsername() { return username; }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(getJdbcUrl(), username, password);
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
// SECTION 3: DATA ACCESS LAYER (ERPDatabase)
// =============================================================================

/**
 * Handles all parameterized PostgreSQL JDBC operations for CampusERP.
 */
class ERPDatabase {

    private void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException ignored) {}
        }
    }

    private void closeStatement(PreparedStatement ps) {
        if (ps != null) {
            try { ps.close(); } catch (SQLException ignored) {}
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

    // --- Dashboard Aggregates ---

    public int getTotalStudents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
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
                if (total == 0) return "N/A";
                double pct = (present * 100.0) / total;
                return String.format("%.1f%%", pct);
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
            return rs.next() ? rs.getInt(1) : 0;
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
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    // --- Student Operations ---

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
                list.add(new Student(
                    rs.getInt("student_id"),
                    rs.getString("roll_number"),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getInt("semester")
                ));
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
                     "WHERE LOWER(roll_number) LIKE LOWER(?) OR LOWER(name) LIKE LOWER(?) OR LOWER(department) LIKE LOWER(?) " +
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
            ps.setString(3, pattern);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Student(
                    rs.getInt("student_id"),
                    rs.getString("roll_number"),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getInt("semester")
                ));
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
            return ps.executeUpdate() > 0;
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
                if (rs.next()) return true;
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
            return ps.executeUpdate() > 0;
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    // --- Attendance Operations ---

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
            return ps.executeUpdate() > 0;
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
        ArrayList<String> list = new ArrayList<String>();
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getDate("attendance_date") + " : " + rs.getString("status"));
            }
            return list;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public String getStudentAttendancePercentage(int studentId) throws SQLException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END), 0) FROM attendance WHERE student_id = ?";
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
                if (total == 0) return "No attendance records recorded yet.";
                double pct = (present * 100.0) / total;
                return String.format("%.1f%% (%d of %d days present)", pct, present, total);
            }
            return "No attendance records recorded yet.";
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    // --- Results & Exam Operations ---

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
            return ps.executeUpdate() > 0;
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
            sb.append(String.format("%-32s %-12s %-10s %-10s\n", "SUBJECT NAME", "MARKS", "GRADE", "STATUS"));
            sb.append("----------------------------------------------------------------------\n");

            int count = 0;
            int total = 0;
            boolean failedAny = false;

            while (rs.next()) {
                count++;
                String sub = rs.getString("subject");
                int m = rs.getInt("marks");
                total += m;
                String grade = calculateGrade(m);
                String status = (m >= 40) ? "PASS" : "FAIL";
                if (m < 40) failedAny = true;
                sb.append(String.format("%-32s %-12d %-10s %-10s\n", sub, m, grade, status));
            }

            if (count == 0) {
                return "No exam marks recorded for Semester " + semester + ".";
            }

            double avg = (double) total / count;
            sb.append("----------------------------------------------------------------------\n");
            sb.append(String.format("Total Marks: %d / %d   |   Average: %.2f%%   |   Overall Grade: %s\n",
                    total, (count * 100), avg, calculateGrade(avg)));
            sb.append(String.format("Academic Result: %s\n", (failedAny ? "FAILED (Backlog Present)" : "PASSED WITH DISTINCTION")));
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

    // --- Fee Operations ---

    public String setTotalFee(int studentId, int semester, int totalFee) throws SQLException {
        int[] existing = getFeeDetails(studentId, semester);
        if (existing != null) {
            int currentPaid = existing[1];
            if (totalFee < currentPaid) {
                return "INVALID: New total fee (Rs. " + totalFee + ") cannot be less than already paid amount (Rs. " + currentPaid + ").";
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
                return "SUCCESS: Semester " + semester + " total fee updated to Rs. " + totalFee;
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
                return "SUCCESS: Semester " + semester + " fee initialized at Rs. " + totalFee;
            } finally {
                closeStatement(ps);
                DatabaseConnection.closeConnection(conn);
            }
        }
    }

    public boolean recordPayment(int studentId, int semester, int paymentAmount) throws SQLException {
        String sql = "UPDATE fees SET paid_amount = paid_amount + ? WHERE student_id = ? AND semester = ? AND (paid_amount + ?) <= total_fee";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, paymentAmount);
            ps.setInt(2, studentId);
            ps.setInt(3, semester);
            ps.setInt(4, paymentAmount);
            return ps.executeUpdate() > 0;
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
// SECTION 4: MODERN UI THEME & COMPONENT STYLING
// =============================================================================

/**
 * Modern design system providing cohesive colors, typography, and styled widgets.
 */
class UITheme {
    // Elegant Slate & Indigo Palette
    public static final Color SIDEBAR_BG      = new Color(15, 23, 42);      // Slate 900
    public static final Color SIDEBAR_HOVER   = new Color(30, 41, 59);      // Slate 800
    public static final Color SIDEBAR_ACTIVE  = new Color(37, 99, 235);     // Royal Blue
    public static final Color HEADER_BG       = new Color(15, 23, 42);      // Slate 900
    public static final Color CONTENT_BG      = new Color(248, 250, 252);   // Slate 50
    public static final Color CARD_BG         = Color.WHITE;
    public static final Color BORDER_COLOR    = new Color(226, 232, 240);   // Slate 200

    public static final Color PRIMARY         = new Color(37, 99, 235);     // Blue 600
    public static final Color PRIMARY_DARK    = new Color(29, 78, 216);     // Blue 700
    public static final Color SECONDARY       = new Color(100, 116, 139);   // Slate 500
    public static final Color SUCCESS         = new Color(16, 185, 129);    // Emerald 500
    public static final Color DANGER          = new Color(239, 68, 68);     // Rose 500
    public static final Color WARNING         = new Color(245, 158, 11);    // Amber 500
    public static final Color TEAL            = new Color(13, 148, 136);    // Teal 600

    public static final Color TEXT_MAIN       = new Color(15, 23, 42);      // Slate 900
    public static final Color TEXT_MUTED      = new Color(100, 116, 139);   // Slate 500
    public static final Color TEXT_LIGHT      = new Color(241, 245, 249);   // Slate 100

    // Typography
    public static final Font FONT_TITLE       = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SECTION     = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BOLD        = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_REGULAR     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL       = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_STAT_NUM    = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_MONO        = new Font("Consolas", Font.PLAIN, 13);

    public static Border createCardBorder() {
        Border line = BorderFactory.createLineBorder(BORDER_COLOR, 1, true);
        Border pad = BorderFactory.createEmptyBorder(16, 18, 16, 18);
        return BorderFactory.createCompoundBorder(line, pad);
    }

    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(createCardBorder());
        return card;
    }

    public static JButton createButton(String text, final Color bgColor) {
        final JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(
                        Math.min(255, bgColor.getRed() + 20),
                        Math.min(255, bgColor.getGreen() + 20),
                        Math.min(255, bgColor.getBlue() + 20)
                    ));
                } else {
                    g2.setColor(bgColor);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return btn;
    }

    public static JButton createNavButton(String text) {
        final JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, SIDEBAR_BG),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        return btn;
    }

    public static void setNavButtonActive(JButton btn, boolean active) {
        if (active) {
            btn.setBackground(SIDEBAR_HOVER);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, SIDEBAR_ACTIVE),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
            ));
        } else {
            btn.setBackground(SIDEBAR_BG);
            btn.setForeground(new Color(203, 213, 225));
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, SIDEBAR_BG),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
            ));
        }
    }

    public static JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_REGULAR);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(FONT_REGULAR);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return pf;
    }

    public static JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT_MAIN);
        return label;
    }
}

// =============================================================================
// SECTION 5: APPLICATION SHELL (ERPFrame)
// =============================================================================

class ERPFrame extends JFrame implements ActionListener {
    public static final String SCREEN_DASHBOARD  = "DASHBOARD";
    public static final String SCREEN_STUDENTS   = "STUDENTS";
    public static final String SCREEN_ATTENDANCE = "ATTENDANCE";
    public static final String SCREEN_RESULTS    = "RESULTS";
    public static final String SCREEN_FEES       = "FEES";

    private static final String VIEW_LOGIN = "VIEW_LOGIN";
    private static final String VIEW_MAIN  = "VIEW_MAIN";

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
    private JLabel lblHeaderScreen;

    public ERPFrame() {
        db = new ERPDatabase();
        initFrame();
    }

    private void initFrame() {
        setTitle("CampusERP — Mini College ERP System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1140, 720);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);

        rootLayout = new CardLayout();
        rootPanel = new JPanel(rootLayout);

        // 1. Login View
        loginPanel = new LoginPanel(this, db);
        rootPanel.add(loginPanel, VIEW_LOGIN);

        // 2. Main Administration Shell
        JPanel mainShell = new JPanel(new BorderLayout());

        // Modern Header
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(UITheme.HEADER_BG);
        headerBar.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        lblHeaderScreen = new JLabel("CampusERP  |  Academic Management Suite");
        lblHeaderScreen.setFont(UITheme.FONT_SECTION);
        lblHeaderScreen.setForeground(Color.WHITE);

        JLabel lblDbStatus = new JLabel("●  PostgreSQL (port 5432)  |  Administrator");
        lblDbStatus.setFont(UITheme.FONT_SMALL);
        lblDbStatus.setForeground(new Color(52, 211, 153)); // Soft green

        headerBar.add(lblHeaderScreen, BorderLayout.WEST);
        headerBar.add(lblDbStatus, BorderLayout.EAST);
        mainShell.add(headerBar, BorderLayout.NORTH);

        // Modern Sleek Sidebar
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));

        // Brand Banner in Sidebar
        JPanel brandBox = new JPanel(new GridLayout(2, 1, 2, 2));
        brandBox.setBackground(UITheme.SIDEBAR_BG);
        brandBox.setBorder(BorderFactory.createEmptyBorder(0, 12, 16, 12));

        JLabel lblBrandName = new JLabel("CampusERP");
        lblBrandName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrandName.setForeground(Color.WHITE);

        JLabel lblBrandSub = new JLabel("College ERP System v2.0");
        lblBrandSub.setFont(UITheme.FONT_SMALL);
        lblBrandSub.setForeground(UITheme.TEXT_MUTED);

        brandBox.add(lblBrandName);
        brandBox.add(lblBrandSub);
        sidebar.add(brandBox, BorderLayout.NORTH);

        // Nav Buttons
        JPanel navMenu = new JPanel(new GridLayout(6, 1, 0, 6));
        navMenu.setBackground(UITheme.SIDEBAR_BG);

        btnNavDashboard  = UITheme.createNavButton("  📊   Dashboard");
        btnNavStudents   = UITheme.createNavButton("  👥   Students");
        btnNavAttendance = UITheme.createNavButton("  📅   Attendance");
        btnNavResults    = UITheme.createNavButton("  📝   Examinations");
        btnNavFees       = UITheme.createNavButton("  💳   Fee Counter");
        btnNavLogout     = UITheme.createNavButton("  🚪   Sign Out");

        btnNavDashboard.addActionListener(this);
        btnNavStudents.addActionListener(this);
        btnNavAttendance.addActionListener(this);
        btnNavResults.addActionListener(this);
        btnNavFees.addActionListener(this);
        btnNavLogout.addActionListener(this);

        navMenu.add(btnNavDashboard);
        navMenu.add(btnNavStudents);
        navMenu.add(btnNavAttendance);
        navMenu.add(btnNavResults);
        navMenu.add(btnNavFees);
        navMenu.add(btnNavLogout);

        sidebar.add(navMenu, BorderLayout.CENTER);
        mainShell.add(sidebar, BorderLayout.WEST);

        // Content Area with CardLayout
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);

        dashboardPanel  = new DashboardPanel(this, db);
        studentPanel    = new StudentPanel(db);
        attendancePanel = new AttendancePanel(db);
        resultPanel     = new ResultPanel(db);
        feePanel        = new FeePanel(db);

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
        UITheme.setNavButtonActive(btnNavDashboard, false);
        UITheme.setNavButtonActive(btnNavStudents, false);
        UITheme.setNavButtonActive(btnNavAttendance, false);
        UITheme.setNavButtonActive(btnNavResults, false);
        UITheme.setNavButtonActive(btnNavFees, false);

        if (SCREEN_DASHBOARD.equals(screenName)) {
            UITheme.setNavButtonActive(btnNavDashboard, true);
            lblHeaderScreen.setText("CampusERP  |  Administration Dashboard");
            dashboardPanel.refreshStatistics();
        } else if (SCREEN_STUDENTS.equals(screenName)) {
            UITheme.setNavButtonActive(btnNavStudents, true);
            lblHeaderScreen.setText("CampusERP  |  Student Records & Enrollment");
            studentPanel.refreshData();
        } else if (SCREEN_ATTENDANCE.equals(screenName)) {
            UITheme.setNavButtonActive(btnNavAttendance, true);
            lblHeaderScreen.setText("CampusERP  |  Daily Attendance Management");
            attendancePanel.refreshData();
        } else if (SCREEN_RESULTS.equals(screenName)) {
            UITheme.setNavButtonActive(btnNavResults, true);
            lblHeaderScreen.setText("CampusERP  |  Examinations & Performance");
            resultPanel.refreshData();
        } else if (SCREEN_FEES.equals(screenName)) {
            UITheme.setNavButtonActive(btnNavFees, true);
            lblHeaderScreen.setText("CampusERP  |  Accounts & Fee Counter");
            feePanel.refreshData();
        }
        contentLayout.show(contentPanel, screenName);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnNavDashboard)  showScreen(SCREEN_DASHBOARD);
        else if (s == btnNavStudents)   showScreen(SCREEN_STUDENTS);
        else if (s == btnNavAttendance) showScreen(SCREEN_ATTENDANCE);
        else if (s == btnNavResults)    showScreen(SCREEN_RESULTS);
        else if (s == btnNavFees)       showScreen(SCREEN_FEES);
        else if (s == btnNavLogout) {
            loginPanel.resetLoginFields();
            rootLayout.show(rootPanel, VIEW_LOGIN);
        }
    }
}

// =============================================================================
// SECTION 6: LOGIN PANEL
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
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        // Top Banner
        JPanel banner = new JPanel(new GridLayout(2, 1, 4, 4));
        banner.setBackground(UITheme.HEADER_BG);
        banner.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel lblTitle = new JLabel("CampusERP — College ERP System", SwingConstants.CENTER);
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Administrator Login & PostgreSQL Session Configuration", SwingConstants.CENTER);
        lblSub.setFont(UITheme.FONT_REGULAR);
        lblSub.setForeground(new Color(203, 213, 225));

        banner.add(lblTitle);
        banner.add(lblSub);
        add(banner, BorderLayout.NORTH);

        // Center Split Cards
        JPanel centerContainer = new JPanel(new GridLayout(1, 2, 24, 0));
        centerContainer.setBackground(UITheme.CONTENT_BG);

        // Card 1: Admin Login
        JPanel loginCard = UITheme.createCard();
        loginCard.setLayout(new BorderLayout(12, 16));

        JLabel lblLoginHeader = new JLabel("Administrator Authentication");
        lblLoginHeader.setFont(UITheme.FONT_SECTION);
        lblLoginHeader.setForeground(UITheme.TEXT_MAIN);
        loginCard.add(lblLoginHeader, BorderLayout.NORTH);

        JPanel loginForm = new JPanel(new GridLayout(3, 2, 10, 14));
        loginForm.setBackground(UITheme.CARD_BG);

        txtAdminUser = UITheme.createTextField();
        txtAdminUser.setText("admin");
        txtAdminPass = UITheme.createPasswordField();
        txtAdminPass.setText("admin123");

        JLabel lblHintT = new JLabel("Demo Account:");
        lblHintT.setFont(UITheme.FONT_SMALL);
        lblHintT.setForeground(UITheme.TEXT_MUTED);

        JLabel lblHintV = new JLabel("admin / admin123");
        lblHintV.setFont(UITheme.FONT_BOLD);
        lblHintV.setForeground(UITheme.PRIMARY);

        loginForm.add(new JLabel("Username:"));
        loginForm.add(txtAdminUser);
        loginForm.add(new JLabel("Password:"));
        loginForm.add(txtAdminPass);
        loginForm.add(lblHintT);
        loginForm.add(lblHintV);
        loginCard.add(loginForm, BorderLayout.CENTER);

        JPanel loginButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        loginButtons.setBackground(UITheme.CARD_BG);
        btnClear = UITheme.createButton("Clear", UITheme.SECONDARY);
        btnLogin = UITheme.createButton("Sign In  ➔", UITheme.PRIMARY);
        btnClear.addActionListener(this);
        btnLogin.addActionListener(this);
        loginButtons.add(btnClear);
        loginButtons.add(btnLogin);
        loginCard.add(loginButtons, BorderLayout.SOUTH);

        // Card 2: Database Configuration
        JPanel dbCard = UITheme.createCard();
        dbCard.setLayout(new BorderLayout(12, 14));

        JLabel lblDbHeader = new JLabel("PostgreSQL Session Settings");
        lblDbHeader.setFont(UITheme.FONT_SECTION);
        lblDbHeader.setForeground(UITheme.TEXT_MAIN);
        dbCard.add(lblDbHeader, BorderLayout.NORTH);

        JPanel dbForm = new JPanel(new GridLayout(5, 2, 10, 10));
        dbForm.setBackground(UITheme.CARD_BG);

        txtDbHost = UITheme.createTextField();
        txtDbHost.setText("localhost");
        txtDbPort = UITheme.createTextField();
        txtDbPort.setText("5432");
        txtDbName = UITheme.createTextField();
        txtDbName.setText("campus_erp");
        txtDbUser = UITheme.createTextField();
        txtDbUser.setText("postgres");
        txtDbPass = UITheme.createPasswordField();
        txtDbPass.setText("Atulx8@69");

        dbForm.add(new JLabel("Host:"));
        dbForm.add(txtDbHost);
        dbForm.add(new JLabel("Port:"));
        dbForm.add(txtDbPort);
        dbForm.add(new JLabel("Database:"));
        dbForm.add(txtDbName);
        dbForm.add(new JLabel("User:"));
        dbForm.add(txtDbUser);
        dbForm.add(new JLabel("Password:"));
        dbForm.add(txtDbPass);
        dbCard.add(dbForm, BorderLayout.CENTER);

        JPanel dbButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        dbButtons.setBackground(UITheme.CARD_BG);
        btnTestDb = UITheme.createButton("Ping Database", UITheme.TEAL);
        btnTestDb.addActionListener(this);
        dbButtons.add(btnTestDb);
        dbCard.add(dbButtons, BorderLayout.SOUTH);

        centerContainer.add(loginCard);
        centerContainer.add(dbCard);
        add(centerContainer, BorderLayout.CENTER);

        // Status Footer
        lblStatus = new JLabel("Ready. Verify connection or click Sign In to access dashboard.", SwingConstants.CENTER);
        lblStatus.setFont(UITheme.FONT_BOLD);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    private boolean applyDbSettings() {
        String host = txtDbHost.getText().trim();
        String port = txtDbPort.getText().trim();
        String dbName = txtDbName.getText().trim();
        String dbUser = txtDbUser.getText().trim();
        String dbPass = new String(txtDbPass.getPassword());

        if (host.isEmpty() || port.isEmpty() || dbName.isEmpty() || dbUser.isEmpty()) {
            showStatus("Please complete all PostgreSQL connection fields.", UITheme.DANGER);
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
        showStatus("Signed out. Re-enter credentials to continue.", UITheme.TEXT_MUTED);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnClear) {
            txtAdminUser.setText("");
            txtAdminPass.setText("");
            showStatus("Login fields cleared.", UITheme.TEXT_MUTED);
        } else if (s == btnTestDb) {
            if (!applyDbSettings()) return;
            try {
                if (db.testConnection()) {
                    showStatus("SUCCESS: Connected to PostgreSQL (" + DatabaseConnection.getJdbcUrl() + ").", UITheme.SUCCESS);
                }
            } catch (SQLException ex) {
                showStatus("Connection Failed: " + ex.getMessage(), UITheme.DANGER);
            }
        } else if (s == btnLogin) {
            String u = txtAdminUser.getText().trim();
            String p = new String(txtAdminPass.getPassword());

            if (u.isEmpty() || p.isEmpty()) {
                showStatus("Please enter administrator username and password.", UITheme.DANGER);
                return;
            }
            if (!u.equals(DEMO_USER) || !p.equals(DEMO_PASS)) {
                showStatus("Invalid administrator credentials.", UITheme.DANGER);
                return;
            }
            if (!applyDbSettings()) return;

            try {
                if (db.testConnection()) {
                    showStatus("Authentication successful! Loading system...", UITheme.SUCCESS);
                    mainFrame.onLoginSuccess();
                }
            } catch (SQLException ex) {
                showStatus("Admin valid, but PostgreSQL connection failed: " + ex.getMessage(), UITheme.DANGER);
            }
        }
    }
}

// =============================================================================
// SECTION 7: DASHBOARD PANEL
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
        setLayout(new BorderLayout(18, 18));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Top Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.CONTENT_BG);
        topBar.add(UITheme.createHeading("System Overview & Live Metrics"), BorderLayout.WEST);

        btnRefresh = UITheme.createButton("🔄  Refresh Live Data", UITheme.PRIMARY);
        btnRefresh.addActionListener(this);
        topBar.add(btnRefresh, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Center Container
        JPanel centerPanel = new JPanel(new BorderLayout(18, 18));
        centerPanel.setBackground(UITheme.CONTENT_BG);

        // 4 Modern Stat Cards
        JPanel cardsGrid = new JPanel(new GridLayout(2, 2, 16, 16));
        cardsGrid.setBackground(UITheme.CONTENT_BG);

        lblTotalStudentsValue = new JLabel("0", SwingConstants.LEFT);
        lblAttendanceValue    = new JLabel("N/A", SwingConstants.LEFT);
        lblFeesCollectedValue = new JLabel("Rs. 0", SwingConstants.LEFT);
        lblPendingFeesValue   = new JLabel("Rs. 0", SwingConstants.LEFT);

        cardsGrid.add(createStatCard("Total Enrolled Students", lblTotalStudentsValue, UITheme.PRIMARY, "Active records in database"));
        cardsGrid.add(createStatCard("Overall Attendance Rate", lblAttendanceValue, UITheme.SUCCESS, "Aggregated across all classes"));
        cardsGrid.add(createStatCard("Total Fees Collected", lblFeesCollectedValue, UITheme.TEAL, "Cumulative tuition revenue"));
        cardsGrid.add(createStatCard("Pending Tuition Dues", lblPendingFeesValue, UITheme.DANGER, "Outstanding semester balances"));

        centerPanel.add(cardsGrid, BorderLayout.CENTER);

        // Quick Module Navigation Card
        JPanel quickNavCard = UITheme.createCard();
        quickNavCard.setLayout(new BorderLayout(12, 12));

        JLabel lblQuick = new JLabel("Quick Management Actions");
        lblQuick.setFont(UITheme.FONT_SECTION);
        lblQuick.setForeground(UITheme.TEXT_MAIN);
        quickNavCard.add(lblQuick, BorderLayout.NORTH);

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        navButtons.setBackground(UITheme.CARD_BG);

        btnGoStudents   = UITheme.createButton("👥  Student Directory", UITheme.PRIMARY);
        btnGoAttendance = UITheme.createButton("📅  Daily Attendance", UITheme.PRIMARY);
        btnGoResults    = UITheme.createButton("📝  Examinations & Marks", UITheme.PRIMARY);
        btnGoFees       = UITheme.createButton("💳  Fee Counter & Receipts", UITheme.PRIMARY);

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

        // Bottom Status
        lblStatus = new JLabel("Live database statistics synchronized.");
        lblStatus.setFont(UITheme.FONT_REGULAR);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    private JPanel createStatCard(String title, JLabel valLabel, Color accentColor, String subtitle) {
        JPanel card = UITheme.createCard();
        card.setLayout(new BorderLayout(8, 8));

        JPanel topBox = new JPanel(new BorderLayout());
        topBox.setBackground(UITheme.CARD_BG);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.FONT_BOLD);
        lblTitle.setForeground(UITheme.TEXT_MUTED);
        topBox.add(lblTitle, BorderLayout.WEST);

        valLabel.setFont(UITheme.FONT_STAT_NUM);
        valLabel.setForeground(accentColor);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        card.add(topBox, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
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

            lblStatus.setText("Metrics refreshed successfully from PostgreSQL.");
            lblStatus.setForeground(UITheme.SUCCESS);
        } catch (SQLException ex) {
            lblStatus.setText("Failed to load metrics: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnRefresh) refreshStatistics();
        else if (s == btnGoStudents)   mainFrame.showScreen(ERPFrame.SCREEN_STUDENTS);
        else if (s == btnGoAttendance) mainFrame.showScreen(ERPFrame.SCREEN_ATTENDANCE);
        else if (s == btnGoResults)    mainFrame.showScreen(ERPFrame.SCREEN_RESULTS);
        else if (s == btnGoFees)       mainFrame.showScreen(ERPFrame.SCREEN_FEES);
    }
}

// =============================================================================
// SECTION 8: STUDENT MANAGEMENT PANEL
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
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.createHeading("Student Enrollment & Records"), BorderLayout.NORTH);

        JPanel mainSplit = new JPanel(new GridLayout(1, 2, 20, 0));
        mainSplit.setBackground(UITheme.CONTENT_BG);

        // Form Card
        JPanel formCard = UITheme.createCard();
        formCard.setLayout(new BorderLayout(12, 14));

        JLabel lblFormTitle = new JLabel("Student Information Form");
        lblFormTitle.setFont(UITheme.FONT_SECTION);
        lblFormTitle.setForeground(UITheme.TEXT_MAIN);
        formCard.add(lblFormTitle, BorderLayout.NORTH);

        JPanel fieldsGrid = new JPanel(new GridLayout(5, 2, 10, 12));
        fieldsGrid.setBackground(UITheme.CARD_BG);

        txtStudentId = UITheme.createTextField();
        txtStudentId.setEditable(false);
        txtStudentId.setBackground(new Color(241, 245, 249));
        txtRollNumber = UITheme.createTextField();
        txtName = UITheme.createTextField();
        txtDepartment = UITheme.createTextField();
        txtSemester = UITheme.createTextField();

        fieldsGrid.add(new JLabel("Student ID (Auto):"));
        fieldsGrid.add(txtStudentId);
        fieldsGrid.add(new JLabel("Roll Number:"));
        fieldsGrid.add(txtRollNumber);
        fieldsGrid.add(new JLabel("Student Full Name:"));
        fieldsGrid.add(txtName);
        fieldsGrid.add(new JLabel("Department (e.g., CSE):"));
        fieldsGrid.add(txtDepartment);
        fieldsGrid.add(new JLabel("Current Semester (1-8):"));
        fieldsGrid.add(txtSemester);
        formCard.add(fieldsGrid, BorderLayout.CENTER);

        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formButtons.setBackground(UITheme.CARD_BG);
        btnAdd    = UITheme.createButton("Add Student", UITheme.PRIMARY);
        btnUpdate = UITheme.createButton("Update", UITheme.SUCCESS);
        btnDelete = UITheme.createButton("Delete", UITheme.DANGER);
        btnClear  = UITheme.createButton("Clear", UITheme.SECONDARY);

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);

        formButtons.add(btnAdd);
        formButtons.add(btnUpdate);
        formButtons.add(btnDelete);
        formButtons.add(btnClear);
        formCard.add(formButtons, BorderLayout.SOUTH);

        // List / Search Card
        JPanel listCard = UITheme.createCard();
        listCard.setLayout(new BorderLayout(10, 12));

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBackground(UITheme.CARD_BG);
        txtSearch = UITheme.createTextField();
        btnSearch  = UITheme.createButton("Search", UITheme.PRIMARY);
        btnShowAll = UITheme.createButton("Show All", UITheme.SECONDARY);
        btnSearch.addActionListener(this);
        btnShowAll.addActionListener(this);

        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBtns.setBackground(UITheme.CARD_BG);
        searchBtns.add(btnSearch);
        searchBtns.add(btnShowAll);

        searchBar.add(new JLabel("🔍  Filter:"), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(searchBtns, BorderLayout.EAST);
        listCard.add(searchBar, BorderLayout.NORTH);

        listModel = new DefaultListModel<Student>();
        studentList = new JList<Student>(listModel);
        studentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentList.setFont(UITheme.FONT_REGULAR);
        studentList.addListSelectionListener(this);

        // Modern Custom List Renderer
        studentList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Student) {
                    Student s = (Student) value;
                    l.setText("   👤  " + s.getRollNumber() + "  —  " + s.getName() + "  [" + s.getDepartment() + " | Sem " + s.getSemester() + "]");
                }
                l.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                if (isSelected) {
                    l.setBackground(new Color(239, 246, 255));
                    l.setForeground(UITheme.PRIMARY);
                    l.setFont(UITheme.FONT_BOLD);
                } else {
                    l.setBackground(index % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    l.setForeground(UITheme.TEXT_MAIN);
                }
                return l;
            }
        });

        listCard.add(new JScrollPane(studentList), BorderLayout.CENTER);

        mainSplit.add(formCard);
        mainSplit.add(listCard);
        add(mainSplit, BorderLayout.CENTER);

        lblStatus = new JLabel("Select any student from the list to view/modify details, or fill the form to register.");
        lblStatus.setFont(UITheme.FONT_BOLD);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    public void refreshData() {
        loadStudents(null);
    }

    private void loadStudents(String kw) {
        listModel.clear();
        try {
            ArrayList<Student> list = (kw == null || kw.trim().isEmpty())
                ? db.getAllStudents()
                : db.searchStudents(kw);

            for (int i = 0; i < list.size(); i++) {
                listModel.addElement(list.get(i));
            }
            lblStatus.setText("Loaded " + list.size() + " student record(s).");
            lblStatus.setForeground(UITheme.SUCCESS);
        } catch (SQLException ex) {
            lblStatus.setText("Database Error: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER);
        }
    }

    private void clearFields() {
        txtStudentId.setText("");
        txtRollNumber.setText("");
        txtName.setText("");
        txtDepartment.setText("");
        txtSemester.setText("");
        studentList.clearSelection();
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            Student s = studentList.getSelectedValue();
            if (s != null) {
                txtStudentId.setText(String.valueOf(s.getStudentId()));
                txtRollNumber.setText(s.getRollNumber());
                txtName.setText(s.getName());
                txtDepartment.setText(s.getDepartment());
                txtSemester.setText(String.valueOf(s.getSemester()));
                lblStatus.setText("Selected student: " + s.getName());
                lblStatus.setForeground(UITheme.PRIMARY);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btnClear) {
            clearFields();
            lblStatus.setText("Form cleared.");
            lblStatus.setForeground(UITheme.TEXT_MUTED);
        } else if (src == btnSearch) {
            loadStudents(txtSearch.getText().trim());
        } else if (src == btnShowAll) {
            txtSearch.setText("");
            loadStudents(null);
        } else if (src == btnAdd) {
            String roll = txtRollNumber.getText().trim();
            String name = txtName.getText().trim();
            String dept = txtDepartment.getText().trim();
            String semStr = txtSemester.getText().trim();

            if (roll.isEmpty() || name.isEmpty() || dept.isEmpty() || semStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all student fields.", "Validation Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int sem = Integer.parseInt(semStr);
                if (sem < 1 || sem > 8) {
                    JOptionPane.showMessageDialog(this, "Semester must be an integer between 1 and 8.", "Invalid Semester", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                db.addStudent(new Student(0, roll, name, dept, sem));
                lblStatus.setText("Student " + name + " added successfully!");
                lblStatus.setForeground(UITheme.SUCCESS);
                clearFields();
                loadStudents(null);
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Semester must be a valid numeric digit.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not add student: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (src == btnUpdate) {
            if (txtStudentId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a student from the list first to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int id = Integer.parseInt(txtStudentId.getText());
                int sem = Integer.parseInt(txtSemester.getText().trim());
                if (sem < 1 || sem > 8) {
                    JOptionPane.showMessageDialog(this, "Semester must be between 1 and 8.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                boolean ok = db.updateStudent(new Student(id, txtRollNumber.getText().trim(), txtName.getText().trim(), txtDepartment.getText().trim(), sem));
                if (ok) {
                    lblStatus.setText("Student record updated successfully!");
                    lblStatus.setForeground(UITheme.SUCCESS);
                    loadStudents(null);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (src == btnDelete) {
            if (txtStudentId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a student from the list to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = Integer.parseInt(txtStudentId.getText());
            try {
                if (db.hasDependentRecords(id)) {
                    JOptionPane.showMessageDialog(this, "Cannot delete student because dependent records (attendance, results, or fees) exist.\nReferential integrity restriction (ON DELETE RESTRICT).", "Foreign Key Constraint", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete student: " + txtName.getText() + "?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    db.deleteStudent(id);
                    lblStatus.setText("Student deleted successfully.");
                    lblStatus.setForeground(UITheme.SUCCESS);
                    clearFields();
                    loadStudents(null);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Deletion failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// =============================================================================
// SECTION 9: ATTENDANCE MANAGEMENT PANEL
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
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.createHeading("Daily Attendance Register"), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setBackground(UITheme.CONTENT_BG);

        // Form Card
        JPanel formCard = UITheme.createCard();
        formCard.setLayout(new BorderLayout(12, 14));

        JPanel fieldsGrid = new JPanel(new GridLayout(3, 2, 12, 12));
        fieldsGrid.setBackground(UITheme.CARD_BG);

        cmbStudents = new JComboBox<Student>();
        cmbStudents.setFont(UITheme.FONT_REGULAR);
        cmbStudents.addActionListener(this);

        txtDate = UITheme.createTextField();
        txtDate.setText(new Date(System.currentTimeMillis()).toString());

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        radioPanel.setBackground(UITheme.CARD_BG);
        rbPresent = new JRadioButton("Present (P)", true);
        rbAbsent  = new JRadioButton("Absent (A)", false);
        rbPresent.setBackground(UITheme.CARD_BG);
        rbAbsent.setBackground(UITheme.CARD_BG);
        rbPresent.setFont(UITheme.FONT_BOLD);
        rbAbsent.setFont(UITheme.FONT_BOLD);
        rbPresent.setForeground(UITheme.SUCCESS);
        rbAbsent.setForeground(UITheme.DANGER);

        statusGroup = new ButtonGroup();
        statusGroup.add(rbPresent);
        statusGroup.add(rbAbsent);
        radioPanel.add(rbPresent);
        radioPanel.add(rbAbsent);

        fieldsGrid.add(new JLabel("Select Student:"));
        fieldsGrid.add(cmbStudents);
        fieldsGrid.add(new JLabel("Attendance Date (YYYY-MM-DD):"));
        fieldsGrid.add(txtDate);
        fieldsGrid.add(new JLabel("Attendance Status:"));
        fieldsGrid.add(radioPanel);
        formCard.add(fieldsGrid, BorderLayout.CENTER);

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        buttonsRow.setBackground(UITheme.CARD_BG);
        btnMark        = UITheme.createButton("Mark Attendance", UITheme.PRIMARY);
        btnUpdate      = UITheme.createButton("Update Record", UITheme.SUCCESS);
        btnViewHistory = UITheme.createButton("View History & %", UITheme.SECONDARY);
        btnClear       = UITheme.createButton("Clear", UITheme.SECONDARY);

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
        JPanel historyCard = UITheme.createCard();
        historyCard.setLayout(new BorderLayout(10, 10));

        lblPercentage = new JLabel("Student Attendance: Select student to inspect");
        lblPercentage.setFont(UITheme.FONT_SECTION);
        lblPercentage.setForeground(UITheme.PRIMARY);
        historyCard.add(lblPercentage, BorderLayout.NORTH);

        txtHistory = new JTextArea();
        txtHistory.setEditable(false);
        txtHistory.setFont(UITheme.FONT_MONO);
        historyCard.add(new JScrollPane(txtHistory), BorderLayout.CENTER);

        centerPanel.add(historyCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        lblStatus = new JLabel("Ready to record daily attendance.");
        lblStatus.setFont(UITheme.FONT_REGULAR);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    public void refreshData() {
        cmbStudents.removeActionListener(this);
        cmbStudents.removeAllItems();
        try {
            ArrayList<Student> list = db.getAllStudents();
            for (int i = 0; i < list.size(); i++) {
                cmbStudents.addItem(list.get(i));
            }
            if (list.size() > 0) {
                loadHistory();
            } else {
                txtHistory.setText("No registered students found.");
            }
        } catch (SQLException ex) {
            lblStatus.setText("Error loading students: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER);
        } finally {
            cmbStudents.addActionListener(this);
        }
    }

    private void loadHistory() {
        Student s = (Student) cmbStudents.getSelectedItem();
        if (s == null) return;
        try {
            String pct = db.getStudentAttendancePercentage(s.getStudentId());
            lblPercentage.setText("Attendance for " + s.getName() + ": " + pct);

            ArrayList<String> hist = db.getAttendanceHistory(s.getStudentId());
            StringBuilder sb = new StringBuilder();
            sb.append("======================================================================\n");
            sb.append("ATTENDANCE LOG: ").append(s.getRollNumber()).append(" — ").append(s.getName()).append("\n");
            sb.append("======================================================================\n");
            if (hist.isEmpty()) {
                sb.append("No recorded entries found for this student.\n");
            } else {
                for (int i = 0; i < hist.size(); i++) {
                    sb.append(String.format("  [%02d]  %s\n", (i + 1), hist.get(i)));
                }
            }
            txtHistory.setText(sb.toString());
        } catch (SQLException ex) {
            lblStatus.setText("Error loading attendance: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == cmbStudents || src == btnViewHistory) {
            loadHistory();
        } else if (src == btnClear) {
            txtHistory.setText("");
            lblPercentage.setText("Select student to view attendance statistics.");
        } else if (src == btnMark || src == btnUpdate) {
            Student s = (Student) cmbStudents.getSelectedItem();
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Please select a student.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String dateStr = txtDate.getText().trim();
            Date d;
            try {
                d = Date.valueOf(dateStr);
            } catch (IllegalArgumentException iae) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD (e.g., 2026-11-29).", "Date Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String st = rbPresent.isSelected() ? "Present" : "Absent";
            try {
                if (src == btnMark) {
                    db.markAttendance(s.getStudentId(), d, st);
                    lblStatus.setText("Marked " + st + " for " + s.getName() + " on " + d);
                    lblStatus.setForeground(UITheme.SUCCESS);
                } else {
                    boolean ok = db.updateAttendance(s.getStudentId(), d, st);
                    if (ok) {
                        lblStatus.setText("Updated attendance to " + st + " on " + d);
                        lblStatus.setForeground(UITheme.SUCCESS);
                    } else {
                        lblStatus.setText("No existing attendance found on " + d + " to update.");
                        lblStatus.setForeground(UITheme.WARNING);
                    }
                }
                loadHistory();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Attendance error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// =============================================================================
// SECTION 10: RESULTS & EXAM PANEL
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
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.createHeading("Examination Marks & Grade Sheet"), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setBackground(UITheme.CONTENT_BG);

        // Form Card
        JPanel formCard = UITheme.createCard();
        formCard.setLayout(new BorderLayout(12, 14));

        JPanel fieldsGrid = new JPanel(new GridLayout(4, 2, 12, 12));
        fieldsGrid.setBackground(UITheme.CARD_BG);

        cmbStudents = new JComboBox<Student>();
        cmbStudents.setFont(UITheme.FONT_REGULAR);
        cmbStudents.addActionListener(this);

        txtSemester = UITheme.createTextField();
        txtSubject  = UITheme.createTextField();
        txtMarks    = UITheme.createTextField();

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
        btnAddMarks    = UITheme.createButton("Save Marks", UITheme.PRIMARY);
        btnUpdateMarks = UITheme.createButton("Update Subject", UITheme.SUCCESS);
        btnViewResults = UITheme.createButton("Generate Report", UITheme.SECONDARY);
        btnClear       = UITheme.createButton("Clear", UITheme.SECONDARY);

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
        JPanel reportCard = UITheme.createCard();
        reportCard.setLayout(new BorderLayout(10, 10));

        JLabel lblRepTitle = new JLabel("Official Grade Card (A+: 90+, A: 80-89, B: 70-79, C: 60-69, D: 40-59, F: <40)");
        lblRepTitle.setFont(UITheme.FONT_BOLD);
        lblRepTitle.setForeground(UITheme.TEXT_MAIN);
        reportCard.add(lblRepTitle, BorderLayout.NORTH);

        txtReport = new JTextArea();
        txtReport.setEditable(false);
        txtReport.setFont(UITheme.FONT_MONO);
        reportCard.add(new JScrollPane(txtReport), BorderLayout.CENTER);

        centerPanel.add(reportCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        lblStatus = new JLabel("Select student and semester to view or record academic marks.");
        lblStatus.setFont(UITheme.FONT_REGULAR);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    public void refreshData() {
        cmbStudents.removeActionListener(this);
        cmbStudents.removeAllItems();
        try {
            ArrayList<Student> list = db.getAllStudents();
            for (int i = 0; i < list.size(); i++) {
                cmbStudents.addItem(list.get(i));
            }
            if (list.size() > 0) {
                Student s = (Student) cmbStudents.getSelectedItem();
                txtSemester.setText(String.valueOf(s.getSemester()));
                loadReport();
            } else {
                txtReport.setText("No student records available.");
            }
        } catch (SQLException ex) {
            lblStatus.setText("Error: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER);
        } finally {
            cmbStudents.addActionListener(this);
        }
    }

    private void loadReport() {
        Student s = (Student) cmbStudents.getSelectedItem();
        if (s == null) return;
        try {
            int sem = Integer.parseInt(txtSemester.getText().trim());
            String summary = db.getResultsSummary(s.getStudentId(), sem);
            StringBuilder sb = new StringBuilder();
            sb.append("======================================================================\n");
            sb.append("               CAMPUS COLLEGE OF ENGINEERING & TECHNOLOGY             \n");
            sb.append("                     SEMESTER GRADE SHEET (CS2001)                    \n");
            sb.append("======================================================================\n");
            sb.append(String.format("Student: %-30s Roll Number: %s\n", s.getName(), s.getRollNumber()));
            sb.append(String.format("Dept:    %-30s Semester:    %d\n", s.getDepartment(), sem));
            sb.append("======================================================================\n");
            sb.append(summary);
            txtReport.setText(sb.toString());
        } catch (NumberFormatException nfe) {
            txtReport.setText("Please enter a valid numeric semester digit (1-8).");
        } catch (SQLException ex) {
            txtReport.setText("Error retrieving exam results: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == cmbStudents) {
            Student s = (Student) cmbStudents.getSelectedItem();
            if (s != null) {
                txtSemester.setText(String.valueOf(s.getSemester()));
                loadReport();
            }
        } else if (src == btnViewResults) {
            loadReport();
        } else if (src == btnClear) {
            txtSubject.setText("");
            txtMarks.setText("");
            txtReport.setText("");
        } else if (src == btnAddMarks || src == btnUpdateMarks) {
            Student s = (Student) cmbStudents.getSelectedItem();
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Select a student first.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String sub = txtSubject.getText().trim();
            if (sub.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Subject name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                int sem = Integer.parseInt(txtSemester.getText().trim());
                int marks = Integer.parseInt(txtMarks.getText().trim());
                if (marks < 0 || marks > 100) {
                    JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100.", "Range Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (src == btnAddMarks) {
                    db.addResult(s.getStudentId(), sem, sub, marks);
                    lblStatus.setText("Added marks for " + sub + " (" + marks + ")");
                    lblStatus.setForeground(UITheme.SUCCESS);
                } else {
                    boolean ok = db.updateResult(s.getStudentId(), sem, sub, marks);
                    if (ok) {
                        lblStatus.setText("Updated marks for " + sub + " to " + marks);
                        lblStatus.setForeground(UITheme.SUCCESS);
                    } else {
                        lblStatus.setText("No existing subject '" + sub + "' found to update.");
                        lblStatus.setForeground(UITheme.WARNING);
                    }
                }
                loadReport();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Semester and Marks must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Exam record error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// =============================================================================
// SECTION 11: FEE MANAGEMENT PANEL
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
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.createHeading("Accounts & Fee Collection Counter"), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setBackground(UITheme.CONTENT_BG);

        // Form Card
        JPanel formCard = UITheme.createCard();
        formCard.setLayout(new BorderLayout(12, 14));

        JPanel fieldsGrid = new JPanel(new GridLayout(4, 2, 12, 12));
        fieldsGrid.setBackground(UITheme.CARD_BG);

        cmbStudents = new JComboBox<Student>();
        cmbStudents.setFont(UITheme.FONT_REGULAR);
        cmbStudents.addActionListener(this);

        txtSemester      = UITheme.createTextField();
        txtTotalFee      = UITheme.createTextField();
        txtPaymentAmount = UITheme.createTextField();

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
        btnSetFee         = UITheme.createButton("Set Total Fee", UITheme.PRIMARY);
        btnRecordPayment  = UITheme.createButton("Accept Payment", UITheme.SUCCESS);
        btnViewFee        = UITheme.createButton("View Summary", UITheme.SECONDARY);
        btnClear          = UITheme.createButton("Clear", UITheme.SECONDARY);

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

        // Bottom Summary & Receipt Card
        JPanel receiptCard = UITheme.createCard();
        receiptCard.setLayout(new BorderLayout(12, 12));

        JPanel summaryBar = new JPanel(new GridLayout(1, 3, 16, 0));
        summaryBar.setBackground(UITheme.CARD_BG);

        lblSummaryTotal   = new JLabel("Total Fee: Rs. 0");
        lblSummaryPaid    = new JLabel("Paid: Rs. 0");
        lblSummaryPending = new JLabel("Pending: Rs. 0");

        lblSummaryTotal.setFont(UITheme.FONT_SECTION);
        lblSummaryPaid.setFont(UITheme.FONT_SECTION);
        lblSummaryPending.setFont(UITheme.FONT_SECTION);

        lblSummaryTotal.setForeground(UITheme.TEXT_MAIN);
        lblSummaryPaid.setForeground(UITheme.SUCCESS);
        lblSummaryPending.setForeground(UITheme.DANGER);

        summaryBar.add(lblSummaryTotal);
        summaryBar.add(lblSummaryPaid);
        summaryBar.add(lblSummaryPending);
        receiptCard.add(summaryBar, BorderLayout.NORTH);

        txtReceipt = new JTextArea();
        txtReceipt.setEditable(false);
        txtReceipt.setFont(UITheme.FONT_MONO);
        receiptCard.add(new JScrollPane(txtReceipt), BorderLayout.CENTER);

        centerPanel.add(receiptCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        lblStatus = new JLabel("Initialize semester fee or record simulated payments.");
        lblStatus.setFont(UITheme.FONT_REGULAR);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        add(lblStatus, BorderLayout.SOUTH);
    }

    public void refreshData() {
        cmbStudents.removeActionListener(this);
        cmbStudents.removeAllItems();
        try {
            ArrayList<Student> list = db.getAllStudents();
            for (int i = 0; i < list.size(); i++) {
                cmbStudents.addItem(list.get(i));
            }
            if (list.size() > 0) {
                Student s = (Student) cmbStudents.getSelectedItem();
                txtSemester.setText(String.valueOf(s.getSemester()));
                loadFeeSummary();
            } else {
                txtReceipt.setText("No registered students found.");
            }
        } catch (SQLException ex) {
            lblStatus.setText("Error: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER);
        } finally {
            cmbStudents.addActionListener(this);
        }
    }

    private void loadFeeSummary() {
        Student s = (Student) cmbStudents.getSelectedItem();
        if (s == null) return;
        try {
            int sem = Integer.parseInt(txtSemester.getText().trim());
            int[] details = db.getFeeDetails(s.getStudentId(), sem);
            if (details != null) {
                int tot = details[0];
                int paid = details[1];
                int due = tot - paid;
                lblSummaryTotal.setText("Total Fee: Rs. " + tot);
                lblSummaryPaid.setText("Paid: Rs. " + paid);
                lblSummaryPending.setText("Pending: Rs. " + due);
                txtTotalFee.setText(String.valueOf(tot));

                StringBuilder sb = new StringBuilder();
                sb.append("======================================================================\n");
                sb.append("               CAMPUS COLLEGE OF ENGINEERING & TECHNOLOGY             \n");
                sb.append("                      FEE COUNTER PAYMENT RECEIPT                     \n");
                sb.append("======================================================================\n");
                sb.append(String.format("Receipt Ref:   FEE-%d-%d-%d\n", s.getStudentId(), sem, System.currentTimeMillis() % 100000));
                sb.append(String.format("Student Name:  %-30s Roll Number: %s\n", s.getName(), s.getRollNumber()));
                sb.append(String.format("Department:    %-30s Semester:    %d\n", s.getDepartment(), sem));
                sb.append("----------------------------------------------------------------------\n");
                sb.append(String.format("Total Semester Assessment:           Rs. %,d\n", tot));
                sb.append(String.format("Total Amount Paid to Date:           Rs. %,d\n", paid));
                sb.append(String.format("Remaining Balance Due:               Rs. %,d\n", due));
                sb.append("----------------------------------------------------------------------\n");
                sb.append("Status: ").append(due == 0 ? "PAID IN FULL (CLEAR)" : "PARTIAL PAYMENT (PENDING DUES)").append("\n");
                sb.append("Issued by: Accounts & Bursar Section, CampusERP\n");
                txtReceipt.setText(sb.toString());
            } else {
                lblSummaryTotal.setText("Total Fee: Unset");
                lblSummaryPaid.setText("Paid: Rs. 0");
                lblSummaryPending.setText("Pending: N/A");
                txtReceipt.setText("No fee record initialized for " + s.getName() + " in Semester " + sem + ".\nEnter Total Semester Fee and click 'Set Total Fee'.");
            }
        } catch (NumberFormatException nfe) {
            txtReceipt.setText("Please enter a valid numeric semester digit (1-8).");
        } catch (SQLException ex) {
            txtReceipt.setText("Database error: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == cmbStudents) {
            Student s = (Student) cmbStudents.getSelectedItem();
            if (s != null) {
                txtSemester.setText(String.valueOf(s.getSemester()));
                loadFeeSummary();
            }
        } else if (src == btnViewFee) {
            loadFeeSummary();
        } else if (src == btnClear) {
            txtTotalFee.setText("");
            txtPaymentAmount.setText("");
            txtReceipt.setText("");
        } else if (src == btnSetFee) {
            Student s = (Student) cmbStudents.getSelectedItem();
            if (s == null) return;
            try {
                int sem = Integer.parseInt(txtSemester.getText().trim());
                int tot = Integer.parseInt(txtTotalFee.getText().trim());
                if (tot < 0) {
                    JOptionPane.showMessageDialog(this, "Fee cannot be negative.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String msg = db.setTotalFee(s.getStudentId(), sem, tot);
                lblStatus.setText(msg);
                lblStatus.setForeground(UITheme.SUCCESS);
                loadFeeSummary();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error setting fee: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (src == btnRecordPayment) {
            Student s = (Student) cmbStudents.getSelectedItem();
            if (s == null) return;
            try {
                int sem = Integer.parseInt(txtSemester.getText().trim());
                int pay = Integer.parseInt(txtPaymentAmount.getText().trim());
                if (pay <= 0) {
                    JOptionPane.showMessageDialog(this, "Payment amount must be greater than zero.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                boolean ok = db.recordPayment(s.getStudentId(), sem, pay);
                if (ok) {
                    lblStatus.setText("Payment of Rs. " + pay + " recorded successfully!");
                    lblStatus.setForeground(UITheme.SUCCESS);
                    txtPaymentAmount.setText("");
                    loadFeeSummary();
                } else {
                    JOptionPane.showMessageDialog(this, "Payment exceeds remaining balance or fee not initialized.", "Payment Rejected", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error recording payment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
