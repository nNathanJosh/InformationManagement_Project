import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PamigayGUI app = new PamigayGUI();
            app.setVisible(true);
        });
    }
}