import Service.DatabaseManager;
import Ui.LoginWindow;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Run the GUI in the Event Dispatch Thread (Best Practice)
        SwingUtilities.invokeLater(() -> {

            // 1. LOAD ALL DATA
            // FIX: Use the correct method name 'loadAcademicData'
            DatabaseManager.loadAcademicData();

            // 2. LAUNCH APP
            // Only open the window after data is ready
            new LoginWindow();
        });
    }
}