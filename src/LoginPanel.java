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
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Local demonstration administrator login screen with PostgreSQL
 * session connection settings.
 */
public class LoginPanel extends JPanel implements ActionListener {

    // Local demonstration credentials (educational demo only)
    private static final String DEMO_USER = "admin";
    private static final String DEMO_PASS = "admin123";

    private ERPFrame mainFrame;
    private ERPDatabase db;

    // Admin login fields
    private JTextField txtAdminUser;
    private JPasswordField txtAdminPass;
    private JButton btnLogin;
    private JButton btnClear;

    // PostgreSQL session settings fields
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
        txtAdminUser = new JTextField();
        txtAdminUser.setFont(UITheme.LABEL_FONT);

        JLabel lblPass = new JLabel("Admin Password:");
        lblPass.setFont(UITheme.LABEL_FONT);
        txtAdminPass = new JPasswordField();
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
        txtDbUser = new JTextField();
        txtDbPass = new JPasswordField();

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

    /**
     * Applies the DB fields to DatabaseConnection in memory.
     */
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
        txtAdminUser.setText("");
        txtAdminPass.setText("");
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
