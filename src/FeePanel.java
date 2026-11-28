import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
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
 * Fee Management screen: set semester fee, record simulated payments,
 * view paid/pending balances, and display a simple payment receipt.
 */
public class FeePanel extends JPanel implements ActionListener {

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

    private void loadFeeStatus() {
        Student selected = (Student) cmbStudents.getSelectedItem();
        if (selected == null) {
            return;
        }
        int sem = parseSemester();
        if (sem == -1) {
            return;
        }
        try {
            int[] details = db.getFeeDetails(selected.getStudentId(), sem);
            if (details == null) {
                lblSummaryTotal.setText("Total Fee: Not Set");
                lblSummaryPaid.setText("Paid: Rs. 0");
                lblSummaryPending.setText("Pending: Rs. 0");
                txtReceipt.setText("No fee record found for " + selected.getName() + " (Semester " + sem + ").\n"
                                 + "Use 'Set Total Fee' to create a fee record.");
            } else {
                lblSummaryTotal.setText("Total Fee: Rs. " + details[0]);
                lblSummaryPaid.setText("Paid: Rs. " + details[1]);
                lblSummaryPending.setText("Pending: Rs. " + details[2]);
                txtTotalFee.setText(String.valueOf(details[0]));
            }
        } catch (SQLException ex) {
            lblStatus.setText("Error loading fee status: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
        }
    }

    private void displayReceipt(Student student, int semester, int paidNow, int[] updatedDetails) {
        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("      CampusERP - FEE PAYMENT RECEIPT    \n");
        sb.append("          (SIMULATED RECEIPT)            \n");
        sb.append("=========================================\n");
        sb.append("Date         : ").append(new Date(System.currentTimeMillis()).toString()).append("\n");
        sb.append("Student      : ").append(student.getName()).append("\n");
        sb.append("Roll Number  : ").append(student.getRollNumber()).append("\n");
        sb.append("Department   : ").append(student.getDepartment()).append("\n");
        sb.append("Semester     : ").append(semester).append("\n");
        sb.append("-----------------------------------------\n");
        sb.append("Amount Paid Now : Rs. ").append(paidNow).append("\n");
        sb.append("Total Sem Fee   : Rs. ").append(updatedDetails[0]).append("\n");
        sb.append("Total Paid      : Rs. ").append(updatedDetails[1]).append("\n");
        sb.append("Pending Balance : Rs. ").append(updatedDetails[2]).append("\n");
        sb.append("=========================================\n");
        txtReceipt.setText(sb.toString());
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == cmbStudents) {
            Student selected = (Student) cmbStudents.getSelectedItem();
            if (selected != null) {
                txtSemester.setText(String.valueOf(selected.getSemester()));
                loadFeeStatus();
            }
            return;
        }
        if (source == btnViewFee) {
            loadFeeStatus();
            return;
        }
        if (source == btnClear) {
            txtTotalFee.setText("");
            txtPaymentAmount.setText("");
            txtReceipt.setText("");
            lblStatus.setText("Fee fields cleared.");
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

        if (source == btnSetFee) {
            int totalFee;
            try {
                totalFee = Integer.parseInt(txtTotalFee.getText().trim());
            } catch (NumberFormatException ex) {
                lblStatus.setText("Total Fee must be a valid whole number.");
                lblStatus.setForeground(UITheme.DANGER_RED);
                return;
            }
            if (totalFee < 0) {
                lblStatus.setText("Total Fee cannot be negative.");
                lblStatus.setForeground(UITheme.DANGER_RED);
                return;
            }
            try {
                String result = db.setTotalFee(selected.getStudentId(), sem, totalFee);
                if ("OK".equals(result)) {
                    loadFeeStatus();
                    lblStatus.setText("Total fee set to Rs. " + totalFee + " for Semester " + sem + ".");
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                } else {
                    lblStatus.setText(result);
                    lblStatus.setForeground(UITheme.DANGER_RED);
                }
            } catch (SQLException ex) {
                lblStatus.setText("Database error: " + ex.getMessage());
                lblStatus.setForeground(UITheme.DANGER_RED);
            }
        } else if (source == btnRecordPayment) {
            int payment;
            try {
                payment = Integer.parseInt(txtPaymentAmount.getText().trim());
            } catch (NumberFormatException ex) {
                lblStatus.setText("Payment amount must be a valid whole number.");
                lblStatus.setForeground(UITheme.DANGER_RED);
                return;
            }
            if (payment <= 0) {
                lblStatus.setText("Payment amount must be greater than 0.");
                lblStatus.setForeground(UITheme.DANGER_RED);
                return;
            }
            try {
                boolean updated = db.recordPayment(selected.getStudentId(), sem, payment);
                if (updated) {
                    loadFeeStatus();
                    int[] updatedDetails = db.getFeeDetails(selected.getStudentId(), sem);
                    if (updatedDetails != null) {
                        displayReceipt(selected, sem, payment, updatedDetails);
                    }
                    txtPaymentAmount.setText("");
                    lblStatus.setText("Simulated payment of Rs. " + payment + " recorded.");
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                } else {
                    lblStatus.setText("Payment rejected: either fee is not set for Semester " + sem
                                    + " or payment exceeds pending balance.");
                    lblStatus.setForeground(UITheme.DANGER_RED);
                }
            } catch (SQLException ex) {
                lblStatus.setText("Database error: " + ex.getMessage());
                lblStatus.setForeground(UITheme.DANGER_RED);
            }
        }
    }
}
