import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;

/**
 * Shared colors, fonts, and simple Swing component styling helpers
 * so all screens in CampusERP maintain a clean, consistent look.
 */
public class UITheme {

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

    /**
     * Creates a clean padded card border.
     */
    public static Border createCardBorder() {
        Border line = BorderFactory.createLineBorder(BORDER_GREY, 1);
        Border padding = BorderFactory.createEmptyBorder(14, 16, 14, 16);
        return BorderFactory.createCompoundBorder(line, padding);
    }

    /**
     * Styles a standard action button with background color and white text.
     */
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

    /**
     * Styles a sidebar navigation button.
     */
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

    /**
     * Styles a page heading label.
     */
    public static JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT_DARK);
        return label;
    }
}
