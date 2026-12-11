import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        DataStore.loadAll();
        Runtime.getRuntime().addShutdownHook(new Thread(DataStore::saveAll));
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}