import vue.Fenetre;
import stockage.Registre;
import javax.swing.*;
import java.nio.channels.*;
import java.nio.file.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Path dossier = Path.of(System.getProperty("user.home"), ".parc-java");
                Files.createDirectories(dossier);
                FileChannel canal = FileChannel.open(dossier.resolve("session.lock"),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                if (canal.tryLock() == null) {
                    canal.close();
                    JOptionPane.showMessageDialog(null, "Le registre est déjà ouvert.");
                    return;
                }
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try { canal.close(); } catch (Exception ignored) {}
                }));
                new Fenetre(new Registre(dossier.resolve("parc.properties"))).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Impossible de charger le registre. " + e.getMessage());
            }
        });
    }
}
