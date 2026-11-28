import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Handles all PostgreSQL JDBC operations for CampusERP.
 * Keeps SQL queries separate from Swing GUI classes.
 * Uses PreparedStatement, ResultSet, ArrayList, and try-catch-finally.
 */
public class ERPDatabase {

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

    /**
     * Tests whether the current DatabaseConnection settings can connect to PostgreSQL.
     */
    public boolean testConnection() throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.connect();
            return conn != null && !conn.isClosed();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    // =========================================================================
    // Dashboard Queries
    // =========================================================================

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

    // =========================================================================
    // Student Management
    // =========================================================================

    public ArrayList<Student> getAllStudents() throws SQLException {
        String sql = "SELECT student_id, roll_number, name, department, semester FROM students ORDER BY roll_number";
        ArrayList<Student> list = new ArrayList<Student>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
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
        String sql = "SELECT student_id, roll_number, name, department, semester FROM students "
                   + "WHERE LOWER(roll_number) LIKE ? OR LOWER(name) LIKE ? ORDER BY roll_number";
        ArrayList<Student> list = new ArrayList<Student>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            String pattern = "%" + keyword.toLowerCase() + "%";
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
            ps.setString(1, student.getRollNumber());
            ps.setString(2, student.getName());
            ps.setString(3, student.getDepartment());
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
            ps.setString(1, student.getRollNumber());
            ps.setString(2, student.getName());
            ps.setString(3, student.getDepartment());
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
        String[] queries = {
            "SELECT COUNT(*) FROM attendance WHERE student_id = ?",
            "SELECT COUNT(*) FROM results WHERE student_id = ?",
            "SELECT COUNT(*) FROM fees WHERE student_id = ?"
        };
        Connection conn = null;
        try {
            conn = DatabaseConnection.connect();
            for (int i = 0; i < queries.length; i++) {
                PreparedStatement ps = null;
                ResultSet rs = null;
                try {
                    ps = conn.prepareStatement(queries[i]);
                    ps.setInt(1, studentId);
                    rs = ps.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true;
                    }
                } finally {
                    closeResultSet(rs);
                    closeStatement(ps);
                }
            }
            return false;
        } finally {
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

    // =========================================================================
    // Attendance Management
    // =========================================================================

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
        ArrayList<String> history = new ArrayList<String>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Date d = rs.getDate("attendance_date");
                String status = rs.getString("status");
                history.add(d.toString() + "   |   " + status);
            }
            return history;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public String getStudentAttendancePercentage(int studentId) throws SQLException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END), 0) "
                   + "FROM attendance WHERE student_id = ?";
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
                    return "N/A (0 records)";
                }
                double pct = (present * 100.0) / total;
                return String.format("%.2f%% (%d/%d days)", pct, present, total);
            }
            return "N/A";
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    // =========================================================================
    // Examination and Results
    // =========================================================================

    public void addResult(int studentId, int semester, String subject, int marks) throws SQLException {
        String sql = "INSERT INTO results (student_id, semester, subject, marks) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            ps.setString(3, subject);
            ps.setInt(4, marks);
            ps.executeUpdate();
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    public boolean updateResult(int studentId, int semester, String subject, int marks) throws SQLException {
        String sql = "UPDATE results SET marks = ? WHERE student_id = ? AND semester = ? AND LOWER(subject) = LOWER(?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DatabaseConnection.connect();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, marks);
            ps.setInt(2, studentId);
            ps.setInt(3, semester);
            ps.setString(4, subject);
            int rows = ps.executeUpdate();
            return rows > 0;
        } finally {
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    /**
     * Builds a formatted result report including total, average, grade, and pass/fail status.
     */
    public String getResultsSummary(int studentId, int semester) throws SQLException {
        String sql = "SELECT subject, marks FROM results WHERE student_id = ? AND semester = ? ORDER BY subject";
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
            int count = 0;
            int totalMarks = 0;
            boolean hasFailedSubject = false;

            sb.append("Subject                        | Marks (out of 100) | Grade\n");
            sb.append("-------------------------------------------------------------\n");

            while (rs.next()) {
                String subject = rs.getString("subject");
                int marks = rs.getInt("marks");
                String subjectGrade = calculateGrade(marks);
                if (marks < 40) {
                    hasFailedSubject = true;
                }
                totalMarks += marks;
                count++;
                sb.append(String.format("%-30s | %-18d | %s\n", subject, marks, subjectGrade));
            }

            if (count == 0) {
                return "No marks entered for Semester " + semester + ".\nOverall Grade: N/A";
            }

            double average = (totalMarks * 1.0) / count;
            String overallGrade = calculateGrade(average);
            String resultStatus = hasFailedSubject ? "FAIL (failed in one or more subjects)" : "PASS";

            sb.append("-------------------------------------------------------------\n");
            sb.append("Total Marks : ").append(totalMarks).append(" / ").append(count * 100).append("\n");
            sb.append("Average     : ").append(String.format("%.2f%%", average)).append("\n");
            sb.append("Overall Grade: ").append(overallGrade).append("\n");
            sb.append("Result      : ").append(resultStatus).append("\n");
            return sb.toString();
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }

    /**
     * Illustrative grading rule from the project roadmap:
     * 90-100 A+, 80-89 A, 70-79 B, 60-69 C, 40-59 D, below 40 F.
     */
    public String calculateGrade(double marks) {
        if (marks >= 90) {
            return "A+";
        } else if (marks >= 80) {
            return "A";
        } else if (marks >= 70) {
            return "B";
        } else if (marks >= 60) {
            return "C";
        } else if (marks >= 40) {
            return "D";
        } else {
            return "F";
        }
    }

    // =========================================================================
    // Fee Management
    // =========================================================================

    /**
     * Creates or updates the total semester fee for a student.
     * Prevents setting total_fee lower than already paid_amount.
     */
    public String setTotalFee(int studentId, int semester, int totalFee) throws SQLException {
        String checkSql = "SELECT paid_amount FROM fees WHERE student_id = ? AND semester = ?";
        Connection conn = null;
        PreparedStatement checkPs = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.connect();
            checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, studentId);
            checkPs.setInt(2, semester);
            rs = checkPs.executeQuery();

            if (rs.next()) {
                int alreadyPaid = rs.getInt("paid_amount");
                if (totalFee < alreadyPaid) {
                    return "Cannot set total fee (" + totalFee + ") below already paid amount (" + alreadyPaid + ").";
                }
                String updateSql = "UPDATE fees SET total_fee = ? WHERE student_id = ? AND semester = ?";
                PreparedStatement updatePs = null;
                try {
                    updatePs = conn.prepareStatement(updateSql);
                    updatePs.setInt(1, totalFee);
                    updatePs.setInt(2, studentId);
                    updatePs.setInt(3, semester);
                    updatePs.executeUpdate();
                    return "OK";
                } finally {
                    closeStatement(updatePs);
                }
            } else {
                String insertSql = "INSERT INTO fees (student_id, semester, total_fee, paid_amount) VALUES (?, ?, ?, 0)";
                PreparedStatement insertPs = null;
                try {
                    insertPs = conn.prepareStatement(insertSql);
                    insertPs.setInt(1, studentId);
                    insertPs.setInt(2, semester);
                    insertPs.setInt(3, totalFee);
                    insertPs.executeUpdate();
                    return "OK";
                } finally {
                    closeStatement(insertPs);
                }
            }
        } finally {
            closeResultSet(rs);
            closeStatement(checkPs);
            DatabaseConnection.closeConnection(conn);
        }
    }

    /**
     * Records a simulated fee payment using a single conditional UPDATE
     * to prevent overpayment.
     */
    public boolean recordPayment(int studentId, int semester, int paymentAmount) throws SQLException {
        String sql = "UPDATE fees SET paid_amount = paid_amount + ? "
                   + "WHERE student_id = ? AND semester = ? AND (paid_amount + ?) <= total_fee";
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

    /**
     * Returns [totalFee, paidAmount, pendingAmount] or null if no fee record exists.
     */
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
                int total = rs.getInt("total_fee");
                int paid = rs.getInt("paid_amount");
                int pending = total - paid;
                return new int[] { total, paid, pending };
            }
            return null;
        } finally {
            closeResultSet(rs);
            closeStatement(ps);
            DatabaseConnection.closeConnection(conn);
        }
    }
}
