import modele.*;
import stockage.*;
import vue.Fenetre;
import java.nio.file.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import static stockage.Gestion.*;

public class Verification {
    static JButton chercher(Container parent,String nom){
        for(Component c:parent.getComponents()){
            if(c instanceof JButton b && b.getText()!=null && b.getText().startsWith(nom)) return b;
            if(c instanceof Container enfant){
                JButton r=chercher(enfant,nom);
                if(r!=null)return r;
            }
        }
        return null;
    }
    static void refus(Runnable r) {
        try { r.run(); throw new AssertionError("Opération acceptée à tort"); }
        catch (Erreur attendue) {}
    }
    static void verifier(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        Path dossier = Files.createTempDirectory("test-parc");
        Path fichier = dossier.resolve("test.properties");
        Registre r = new Registre(fichier);
        refus(() -> new Client(0, "Test", "A", " "));
        int id = r.enregistrer(new Client(0, "Exemple", "Lina", "DEMO001"));
        verifier(id == 1);
        refus(() -> r.enregistrer(new Client(0, "Test", "B", "demo 001")));
        int pc = r.enregistrer(new Equipement(0, "PC-047", "Portable", "ThinkPad T14", id));
        refus(() -> r.enregistrer(new Equipement(0, "pc-047", "Portable", "Test", 0)));
        refus(() -> r.supprimer(CLIENT, id));
        refus(() -> r.enregistrer(new Equipement(pc, "PC-047", "Portable", "Test", 99)));
        r.enregistrer(new Equipement(pc, "PC-047", "Portable", "ThinkPad T14", 0));
        r.supprimer(MATERIEL, pc);
        r.supprimer(CLIENT, id);
        Registre suite = new Registre(fichier);
        suite.parcourir(CLIENT, f -> { throw new AssertionError(); });
        suite.parcourir(MATERIEL, f -> { throw new AssertionError(); });
        verifier(suite.enregistrer(new Client(0, "Test", "Lina", "DEMO002")) == 2);
        suite.enregistrer(new Client(2, "Exemple", "Lina", "DEMO002"));
        suite.enregistrer(new Client(0, "Démo", "Yanis", "DEMO003"));
        suite.enregistrer(new Equipement(0, "PC-047", "Portable", "ThinkPad T14", 2));
        suite.enregistrer(new Equipement(0, "EC-125", "Écran", "Dell 24 pouces", 0));
        suite.enregistrer(new Equipement(0, "IM-013", "Imprimante", "LaserJet Pro", 3));
        Registre relu = new Registre(fichier);
        relu.parcourir(CLIENT, f -> { if (f.id == 2) verifier(((Client)f).nom.equals("Exemple")); });
        SwingUtilities.invokeAndWait(() -> {
            Fenetre fenetre = new Fenetre(relu);
            try {
                fenetre.addNotify();
                fenetre.validate();
                JTabbedPane tabs = (JTabbedPane) fenetre.getContentPane().getComponent(0);
                verifier(tabs.getSelectedIndex()==0);
                JPanel accueil = (JPanel) tabs.getSelectedComponent();
                String[] titres={"Clients","Disponibles","Affectés"};
                BufferedImage vue = new BufferedImage(tabs.getWidth(),tabs.getHeight(),BufferedImage.TYPE_INT_RGB);
                Graphics2D dessin = vue.createGraphics();
                tabs.printAll(dessin);
                dessin.dispose();
                ImageIO.write(vue,"png",Path.of("rapport","accueil.png").toFile());
                chercher(accueil,"+").doClick();
                verifier(tabs.getSelectedIndex()==3);
                fenetre.validate();
                JPanel cat=(JPanel)tabs.getSelectedComponent();
                JTable liste=(JTable)((JScrollPane)cat.getComponent(1)).getViewport().getView();
                verifier(liste.getRowCount()>10000);
                Graphics2D cg=vue.createGraphics();
                tabs.printAll(cg);cg.dispose();
                ImageIO.write(vue,"png",Path.of("rapport","catalogue.png").toFile());
                tabs.setSelectedIndex(0);
                for (int k=0;k<3;k++) {
                    JButton carte = chercher(accueil,titres[k]);
                    int attendu = k==1 ? 1 : 2;
                    verifier(carte.getText().endsWith(" " + attendu));
                    carte.doClick();
                    verifier(tabs.getSelectedIndex()==(k==0 ? 1 : 2));
                    JPanel page = (JPanel)tabs.getSelectedComponent();
                    JTable lignes = (JTable)((JScrollPane)page.getComponent(1)).getViewport().getView();
                    verifier(lignes.getRowCount()==attendu);
                    tabs.setSelectedIndex(0);
                }
                for (int i = 0; i < 2; i++) {
                    tabs.setSelectedIndex(i+1);
                    fenetre.validate();
                    JPanel p = (JPanel)tabs.getSelectedComponent();
                    JTable table = (JTable)((JScrollPane)p.getComponent(1)).getViewport().getView();
                    if (i==1) ((JComboBox<?>)((JPanel)((JPanel)p.getComponent(0)).getComponent(1)).getComponent(2)).setSelectedIndex(0);
                    verifier(table.getRowCount() == i + 2);
                    table.setRowSelectionInterval(0, 0);
                    BufferedImage img = new BufferedImage(tabs.getWidth(), tabs.getHeight(), BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = img.createGraphics();
                    tabs.printAll(g);
                    g.dispose();
                    ImageIO.write(img, "png", Path.of("rapport", i == 0 ? "clients.png" : "parc.png").toFile());
                    JPanel outils = (JPanel)((JPanel)p.getComponent(0)).getComponent(1);
                    JTextField champ = (JTextField)outils.getComponent(1);
                    champ.setText(i == 0 ? "demo002" : "PC-047");
                    verifier(table.getRowCount() == 1);
                    if (i == 1) {
                        ((JComboBox<?>)outils.getComponent(2)).setSelectedIndex(1);
                        verifier(table.getRowCount() == 0);
                        champ.setText("");
                        verifier(table.getRowCount() == 1);
                    }
                }
            } catch (Exception e) { throw new RuntimeException(e); }
            finally { fenetre.dispose(); }
        });
        relu.enregistrer(new Equipement(0,"INV-000006","Test","Collision",0));
        String[][] lot={{"Clavier","Test A"},{"Souris","Test B"}};
        verifier(relu.importer(lot,2)==4);
        refus(()->relu.importer(lot,501));
        java.util.Set<String> codes=new java.util.HashSet<>();
        new Registre(fichier).parcourir(MATERIEL,f->verifier(codes.add(f.cle())));
        verifier(codes.size()==8);
        Files.delete(fichier);
        Files.delete(dossier);
        System.out.println("Tests du registre et de Swing réussis");
    }
}



