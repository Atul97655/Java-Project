import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Examination & Results screen: enter/update subject marks,
 * view results, and calculate total, average, and grade.
 */
public class ResultPanel extends JPanel implements ActionListener {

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
        }
        cmbStudents.addActionListener(this);
    }

    private int parseSemester() {
        try {
            int sem = Integer.parseInt(txtSemester.getText().trim());
            if (sem < 1 || sem > 8) {
                lblStatus.setText("Semester must be between 1 and 8.");
                lblStatus.setForeground(UITheme.DANGER_RED);
                return -1;
            }
            return sem;
        } catch (NumberFormatException ex) {
            lblStatus.setText("Semester must be a valid integer (1-8).");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return -1;
        }
    }

    private int parseMarks() {
        try {
            int marks = Integer.parseInt(txtMarks.getText().trim());
            if (marks < 0 || marks > 100) {
                lblStatus.setText("Marks must be between 0 and 100.");
                lblStatus.setForeground(UITheme.DANGER_RED);
                return -1;
            }
            return marks;
        } catch (NumberFormatException ex) {
            lblStatus.setText("Marks must be a valid whole number between 0 and 100.");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return -1;
        }
    }

    private void loadReport() {
        Student selected = (Student) cmbStudents.getSelectedItem();
        if (selected == null) {
            return;
        }
        int sem = parseSemester();
        if (sem == -1) {
            return;
        }
        try {
            String summary = db.getResultsSummary(selected.getStudentId(), sem);
            txtReport.setText("Student: " + selected.toString() + " | Semester: " + sem + "\n\n" + summary);
        } catch (SQLException ex) {
            lblStatus.setText("Error loading results: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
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
            return;
        }
        if (source == btnViewResults) {
            loadReport();
            return;
        }
        if (source == btnClear) {
            txtSubject.setText("");
            txtMarks.setText("");
            lblStatus.setText("Subject and marks fields cleared.");
            lblStatus.setForeground(UITheme.TEXT_MUTED);
            return;
        }

        Student selected = (Student) cmbStudents.getSelectedItem();
        if (selected == null) {
            lblStatus.setText("Please select a student first.");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return;
        }

        int sem = parseSemester();
        if (sem == -1) {
            return;
        }

        String subject = txtSubject.getText().trim();
        if (subject.isEmpty()) {
            lblStatus.setText("Subject name cannot be blank.");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return;
        }

        int marks = parseMarks();
        if (marks == -1) {
            return;
        }

        if (source == btnAddMarks) {
            try {
                db.addResult(selected.getStudentId(), sem, subject, marks);
                loadReport();
                lblStatus.setText("Marks saved for " + subject + ".");
                lblStatus.setForeground(UITheme.SUCCESS_GREEN);
            } catch (SQLException ex) {
                if ("23505".equals(ex.getSQLState())) {
                    lblStatus.setText("Marks for '" + subject + "' in Semester " + sem + " already exist. Use 'Update Marks'.");
                } else {
                    lblStatus.setText("Database error: " + ex.getMessage());
                }
                lblStatus.setForeground(UITheme.DANGER_RED);
            }
        } else if (source == btnUpdateMarks) {
            try {
                if (db.updateResult(selected.getStudentId(), sem, subject, marks)) {
                    loadReport();
                    lblStatus.setText("Marks updated for " + subject + ".");
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                } else {
                    lblStatus.setText("No existing result found for '" + subject + "' in Semester " + sem + ".");
                    lblStatus.setForeground(UITheme.DANGER_RED);
                }
            } catch (SQLException ex) {
                lblStatus.setText("Database error: " + ex.getMessage());
                lblStatus.setForeground(UITheme.DANGER_RED);
            }
        }
    }
}
