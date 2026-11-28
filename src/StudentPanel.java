import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * Student Management screen: Add, View, Search, Update, and Delete students.
 */
public class StudentPanel extends JPanel implements ActionListener, ListSelectionListener {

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
                students = db.searchStudents(keyword.trim());
            }
            for (int i = 0; i < students.size(); i++) {
                listModel.addElement(students.get(i));
            }
            lblStatus.setText("Loaded " + students.size() + " student(s).");
            lblStatus.setForeground(UITheme.TEXT_MUTED);
        } catch (SQLException ex) {
            lblStatus.setText("Error loading students: " + ex.getMessage());
            lblStatus.setForeground(UITheme.DANGER_RED);
        }
    }

    private Student validateForm(boolean requireId) {
        String roll = txtRollNumber.getText().trim();
        String name = txtName.getText().trim();
        String dept = txtDepartment.getText().trim();
        String semText = txtSemester.getText().trim();

        if (roll.isEmpty() || name.isEmpty() || dept.isEmpty() || semText.isEmpty()) {
            lblStatus.setText("Roll Number, Name, Department, and Semester are all required.");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return null;
        }

        int semester;
        try {
            semester = Integer.parseInt(semText);
        } catch (NumberFormatException ex) {
            lblStatus.setText("Semester must be a valid integer between 1 and 8.");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return null;
        }

        if (semester < 1 || semester > 8) {
            lblStatus.setText("Semester must be between 1 and 8.");
            lblStatus.setForeground(UITheme.DANGER_RED);
            return null;
        }

        int id = 0;
        if (requireId) {
            String idText = txtStudentId.getText().trim();
            if (idText.isEmpty()) {
                lblStatus.setText("Please select a student from the list first.");
                lblStatus.setForeground(UITheme.DANGER_RED);
                return null;
            }
            id = Integer.parseInt(idText);
        }

        return new Student(id, roll, name, dept, semester);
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
            }
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == btnClear) {
            clearForm();
            lblStatus.setText("Form cleared.");
            lblStatus.setForeground(UITheme.TEXT_MUTED);
        } else if (source == btnShowAll) {
            txtSearch.setText("");
            loadStudentList(null);
        } else if (source == btnSearch) {
            loadStudentList(txtSearch.getText());
        } else if (source == btnAdd) {
            Student s = validateForm(false);
            if (s == null) {
                return;
            }
            try {
                db.addStudent(s);
                clearForm();
                loadStudentList(null);
                lblStatus.setText("Student added successfully.");
                lblStatus.setForeground(UITheme.SUCCESS_GREEN);
            } catch (SQLException ex) {
                if ("23505".equals(ex.getSQLState())) {
                    lblStatus.setText("Duplicate Roll Number! A student with this roll number already exists.");
                } else {
                    lblStatus.setText("Database error: " + ex.getMessage());
                }
                lblStatus.setForeground(UITheme.DANGER_RED);
            }
        } else if (source == btnUpdate) {
            Student s = validateForm(true);
            if (s == null) {
                return;
            }
            try {
                if (db.updateStudent(s)) {
                    loadStudentList(null);
                    lblStatus.setText("Student updated successfully.");
                    lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                } else {
                    lblStatus.setText("Student record not found.");
                    lblStatus.setForeground(UITheme.DANGER_RED);
                }
            } catch (SQLException ex) {
                if ("23505".equals(ex.getSQLState())) {
                    lblStatus.setText("Duplicate Roll Number! Another student already uses this roll number.");
                } else {
                    lblStatus.setText("Database error: " + ex.getMessage());
                }
                lblStatus.setForeground(UITheme.DANGER_RED);
            }
        } else if (source == btnDelete) {
            String idText = txtStudentId.getText().trim();
            if (idText.isEmpty()) {
                lblStatus.setText("Please select a student from the list to delete.");
                lblStatus.setForeground(UITheme.DANGER_RED);
                return;
            }
            int studentId = Integer.parseInt(idText);
            try {
                if (db.hasDependentRecords(studentId)) {
                    lblStatus.setText("Cannot delete: Student has linked attendance, results, or fee records.");
                    lblStatus.setForeground(UITheme.DANGER_RED);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete student " + txtRollNumber.getText() + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    if (db.deleteStudent(studentId)) {
                        clearForm();
                        loadStudentList(null);
                        lblStatus.setText("Student deleted successfully.");
                        lblStatus.setForeground(UITheme.SUCCESS_GREEN);
                    }
                }
            } catch (SQLException ex) {
                lblStatus.setText("Database error: " + ex.getMessage());
                lblStatus.setForeground(UITheme.DANGER_RED);
            }
        }
    }
}
