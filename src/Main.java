import database.DBConnection;
import gui.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Initialize Database
        DBConnection db = new DBConnection();
        db.connect();
        db.createTablesIfNotExist();

        // Launch Login UI
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(db);
            loginFrame.setVisible(true);
        });
        
        // Add shutdown hook to close DB
        Runtime.getRuntime().addShutdownHook(new Thread(db::disconnect));
    }
}
