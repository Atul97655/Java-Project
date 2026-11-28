import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Attendance Management screen: mark daily attendance, update existing records,
 * view attendance history, and calculate attendance percentage.
 */
public class AttendancePanel extends JPanel implements ActionListener {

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
                loadSelectedStudentHistory();
            } else {
                txtHistory.setText("No students found in database.");
                lblPercentage.setText("Attendance Percentage: N/A");
            }
        } catch (SQLException ex) {
            lblStatus.setText("Error loading students: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
        }
        cmbStudents.addActionListener(this);
    }

    private Date parseValidDate() {
        String dateText = txtDate.getText().trim();
        if (!dateText.matches("\\d{4}-\\d{2}-\\d{2}")) {
            lblStatus.setText("Invalid date format. Please use YYYY-MM-DD.");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return null;
        }
        try {
            Date parsed = Date.valueOf(dateText);
            if (!parsed.toString().equals(dateText)) {
                lblStatus.setText("Invalid calendar date: " + dateText);
                lblStatus.setForeground(UITheme.DANGER_RED);
                return null;
            }
            return parsed;
        } catch (IllegalArgumentException ex) {
            lblStatus.setText("Invalid calendar date. Please use YYYY-MM-DD.");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return null;
        }
    }

    private void loadSelectedStudentHistory() {
        Student selected = (Student) cmbStudents.getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            String pctText = db.getStudentAttendancePercentage(selected.getStudentId());
            lblPercentage.setText("Attendance Percentage: " + pctText);

            ArrayList<String> lines = db.getAttendanceHistory(selected.getStudentId());
            StringBuilder sb = new StringBuilder();
            sb.append("Date         |   Status\n");
            sb.append("-----------------------------\n");
            if (lines.isEmpty()) {
                sb.append("No attendance records found.\n");
            } else {
                for (int i = 0; i < lines.size(); i++) {
                    sb.append(lines.get(i)).append("\n");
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
            loadSelectedStudentHistory();
            return;
        }
        if (source == btnClear) {
            txtDate.setText(new Date(System.currentTimeMillis()).toString());
            rbPresent.setSelected(true);
            lblStatus.setText("Fields reset.");
            lblStatus.setForeground(UITheme.TEXT_MUTED);
            return;
        }

        Student selected = (Student) cmbStudents.getSelectedItem();
        if (selected == null) {
            lblStatus.setText("Please select a student first.");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return;
        }

        Date date = parseValidDate();
        if (date == null) {
            return;
        }

        String status = rbPresent.isSelected() ? "Present" : "Absent";

        if (source == btnMark) {
            try {
                db.markAttendance(selected.getStudentId(), date, status);
                loadSelectedStudentHistory();
                lblStatus.setText("Attendance marked as " + status + " for " + date + ".");
                lblStatus.setForeground(UITheme.SUCCESS_GREEN);
            } catch (SQLException ex) {
                if ("23505".equals(ex.getSQLState())) {
                    lblStatus.setText("Attendance already exists for " + date + ". Click 'Update Attendance' to change it.");
                } else {
                    lblStatus.setText("Database error: " + ex.getMessage());
                }
                lblStatus.setForeground(UITheme.DANGER_RED);
            }
        } else if (source == btnUpdate) {
            try {
                if (db.updateAttendance(selected.getStudentId(), date, status)) {
                    loadSelectedStudentHistory();
                    lblStatus.setText("Attendance updated to " + status + " for " + date + ".");
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                } else {
                    lblStatus.setText("No existing attendance record found for " + date + ". Use 'Mark Attendance' first.");
                    lblStatus.setForeground(UITheme.DANGER_RED);
                }
            } catch (SQLException ex) {
                lblStatus.setText("Database error: " + ex.getMessage());
                lblStatus.setForeground(UITheme.DANGER_RED);
            }
        }
    }
}
