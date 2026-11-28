import javax.swing.SwingUtilities;

/**
 * Application entry point for CampusERP.
 * Implements Runnable so the GUI is launched cleanly on the Swing
 * Event Dispatch Thread without using anonymous classes or lambdas.
 */
public class Main implements Runnable {

    public void run() {
        ERPFrame frame = new ERPFrame();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Main());
    }
}
