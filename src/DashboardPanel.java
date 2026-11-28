import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Dashboard screen displaying live PostgreSQL statistics and quick navigation.
 */
public class DashboardPanel extends JPanel implements ActionListener {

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

    /**
     * Queries PostgreSQL for live dashboard statistics.
     */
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
