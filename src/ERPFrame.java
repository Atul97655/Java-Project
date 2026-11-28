import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Main application window (JFrame) for CampusERP.
 * Manages the Login screen and the main Administration Shell
 * with a dark navy sidebar and CardLayout screen switching.
 */
public class ERPFrame extends JFrame implements ActionListener {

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

    /**
     * Called by LoginPanel when administrator login and DB connection succeed.
     */
    public void onLoginSuccess() {
        rootLayout.show(rootPanel, VIEW_MAIN);
        showScreen(SCREEN_DASHBOARD);
    }

    /**
     * Switches the active module screen and refreshes its database data.
     */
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
