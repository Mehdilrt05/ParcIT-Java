package vue;

import modele.*;
import static vue.Style.*;
import stockage.Gestion;
import static stockage.Gestion.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.*;
import java.util.Locale;

public class Fenetre extends JFrame {
    private final Gestion gestion;
    private final Accueil accueil;
    private final JTabbedPane onglets = new JTabbedPane();
    private final Panneau clients, parc;

    public Fenetre(Gestion gestion) {
        super("Gestion des équipements informatiques");
        this.gestion = gestion;
        clients = new Panneau(true);
        parc = new Panneau(false);
        accueil = new Accueil(gestion, () -> ouvrir(clients,0), () -> ouvrir(parc,1), () -> ouvrir(parc,2), () -> onglets.setSelectedIndex(3));
        onglets.setOpaque(true);
        onglets.addTab("  Accueil  ", accueil);
        onglets.addTab("  Clients  ", clients);
        onglets.addTab("  Équipements  ", parc);
        onglets.addTab("Catalogue",new Catalogue(gestion,()->{
            actualiser();
            ouvrir(parc,0);
            int fin=parc.table.getRowCount()-1;
            if(fin>=0) parc.table.scrollRectToVisible(parc.table.getCellRect(fin,0,true));
        }));
        accueil.table.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseClicked(java.awt.event.MouseEvent e){
                int i=accueil.table.rowAtPoint(e.getPoint());
                if(i<0 || e.getClickCount()!=2)return;
                Object code=accueil.table.getValueAt(i,2);
                ouvrir(parc,0);
                for(int j=0;j<parc.table.getRowCount();j++) if(code.equals(parc.table.getValueAt(j,1))){
                    parc.table.setRowSelectionInterval(j,j);
                    parc.table.scrollRectToVisible(parc.table.getCellRect(j,0,true));
                    break;
                }
            }
        });
        navigation(onglets);
        add(onglets);
        actualiser();
        clients.vider();
        parc.vider();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 640));
        setSize(1250, 720);
        setLocationRelativeTo(null);
    }

    private void ouvrir(Panneau panneau, int filtre) {
        panneau.recherche.setText("");
        panneau.filtre.setSelectedIndex(filtre);
        onglets.setSelectedComponent(panneau);
    }

    private void actualiser() {
        Object ancien = parc.detenteur.getSelectedItem();
        parc.detenteur.removeAllItems();
        parc.detenteur.addItem("Disponible");
        gestion.parcourir(CLIENT, parc.detenteur::addItem);
        if (ancien instanceof Client cl) {
            for (int i=1;i<parc.detenteur.getItemCount();i++)
                if (((Client)parc.detenteur.getItemAt(i)).id==cl.id) parc.detenteur.setSelectedIndex(i);
        }
        clients.afficher();
        parc.afficher();
        // Les compteurs portent sur tout le registre, indépendamment des filtres.
        int[] etats = new int[2];
        gestion.parcourir(MATERIEL, f -> etats[((Equipement) f).clientId == 0 ? 0 : 1]++);
        accueil.actualiser(parc.detenteur.getItemCount() - 1, etats[0], etats[1]);
    }

    private class Panneau extends JPanel {
        final boolean client;
        final String type;
        final JTextField a = new JTextField(), b = new JTextField(), c = new JTextField();
        final JTextField recherche = new JTextField(18);
        final JComboBox<Object> detenteur = new JComboBox<>();
        final JComboBox<String> filtre = new JComboBox<>(new String[]{"Tous les états", "Disponible", "Affecté"});
        final JLabel numero = new JLabel();
        final JButton nouveau = new JButton("Nouveau"), sauver = new JButton("Enregistrer");
        final JButton supprimer = new JButton("Supprimer");
        final DefaultTableModel modele;
        final JTable table;
        int id;

        Panneau(boolean client) {
            this.client = client;
            type = client ? CLIENT : MATERIEL;
            String[] titres = client ? new String[]{"ID", "Nom", "Prénom", "CIN"}
                    : new String[]{"ID", "Code / série", "Catégorie", "Désignation", "Affectation"};
            modele = new DefaultTableModel(titres, 0) {
                @Override public boolean isCellEditable(int i, int j) { return false; }
            };
            table = new JTable(modele);
            initComponents();
            ajouterComponents(titres);
            gererEvenements();
        }

        void initComponents() {
            setLayout(new BorderLayout(20, 18));
            setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
            table.setRowHeight(32);
            table.getColumnModel().getColumn(0).setMaxWidth(52);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            table.getTableHeader().setReorderingAllowed(false);
            table.setSelectionBackground(new Color(197, 234, 235));
            supprimer.setForeground(new Color(155, 40, 40));
            numero.setFont(numero.getFont().deriveFont(Font.BOLD, 15f));
        }

        void ajouterComponents(String[] titres) {
            setBackground(FOND);
            tableau(table);
            if (!client) table.getColumnModel().getColumn(4).setPreferredWidth(130);
            for (JTextField t : new JTextField[]{a,b,c,recherche}) champ(t);
            bouton(sauver,VERT,BLANC);
            bouton(nouveau,new Color(0xE6EFF6),ENCRE);
            bouton(supprimer,new Color(0xFCECEE),new Color(0xA12437));
            numero.setFont(police(18,true));
            numero.setForeground(ENCRE);
            JLabel titre = new JLabel(client ? "Clients" : "Équipements");
            titre.setFont(police(27,true));
            titre.setForeground(ENCRE);
            JPanel haut = new JPanel(new BorderLayout());
            haut.setOpaque(false);
            haut.add(titre, BorderLayout.WEST);
            JPanel outils = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
            outils.setOpaque(false);
            JLabel label = new JLabel("Rechercher");
            label.setLabelFor(recherche);
            label.setFont(police(14,false));
            outils.add(label);
            outils.add(recherche);
            filtre.setPreferredSize(new Dimension(145,35));
            filtre.setFont(police(14,false));
            if (!client) outils.add(filtre);
            JButton effacer = new JButton("Réinitialiser");
            bouton(effacer,BLANC,GRIS);
            effacer.addActionListener(e -> { recherche.setText(""); filtre.setSelectedIndex(0); });
            outils.add(effacer);
            haut.add(outils, BorderLayout.EAST);
            add(haut, BorderLayout.NORTH);
            JScrollPane liste = new JScrollPane(table);
            liste.setBorder(BorderFactory.createLineBorder(TRAIT));
            liste.getViewport().setBackground(BLANC);
            add(liste, BorderLayout.CENTER);
            JPanel formulaire = new JPanel();
            formulaire.setBackground(BLANC);
            formulaire.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(TRAIT),
                BorderFactory.createEmptyBorder(17,18,17,18)));
            formulaire.setLayout(new BoxLayout(formulaire,BoxLayout.Y_AXIS));
            formulaire.setPreferredSize(new Dimension(315,0));
            ligne(formulaire,numero,28);
            JLabel conseil = new JLabel("Identifiant automatique");
            conseil.setForeground(GRIS);
            conseil.setFont(police(13,false));
            ligne(formulaire,conseil,22);
            saisie(formulaire,titres[1],a);
            saisie(formulaire,titres[2],b);
            saisie(formulaire,client ? "Carte nationale (CIN)" : titres[3],c);
            if (!client) saisie(formulaire,"Attribué à",detenteur);
            formulaire.add(Box.createVerticalStrut(20));
            ligne(formulaire,sauver,40);
            formulaire.add(Box.createVerticalStrut(8));
            JPanel actions = new JPanel(new GridLayout(1,0,8,0));
            actions.setOpaque(false);
            actions.add(nouveau); actions.add(supprimer);
            ligne(formulaire,actions,38);
            add(formulaire, BorderLayout.EAST);
            for (JTextField t : new JTextField[]{a,b,c}) t.addActionListener(e -> sauver.doClick());
        }

        void ligne(JPanel p,JComponent composant,int hauteur) {
            composant.setAlignmentX(LEFT_ALIGNMENT);
            composant.setMaximumSize(new Dimension(Integer.MAX_VALUE,hauteur));
            composant.setPreferredSize(new Dimension(260,hauteur));
            p.add(composant);
        }

        void saisie(JPanel p,String nom,JComponent champ) {
            p.add(Box.createVerticalStrut(10));
            JLabel l = new JLabel(nom);
            l.setLabelFor(champ);
            l.setFont(police(13,true));
            l.setForeground(GRIS);
            ligne(p,l,23);
            champ.setFont(police(14,false));
            ligne(p,champ,36);
        }
        void gererEvenements() {
            nouveau.addActionListener(e -> { vider(); a.requestFocusInWindow(); });
            sauver.addActionListener(e -> {
                try {
                    Object choix = detenteur.getSelectedItem();
                    Fiche f = client ? new Client(id, a.getText(), b.getText(), c.getText())
                        : new Equipement(id, a.getText(), b.getText(), c.getText(), choix instanceof Client cl ? cl.id : 0);
                    gestion.enregistrer(f);
                    recherche.setText("");
                    filtre.setSelectedIndex(0);
                    actualiser();
                    vider();
                } catch (Erreur erreur) { alerte(erreur); }
            });
            supprimer.addActionListener(e -> {
                if (JOptionPane.showConfirmDialog(this, "Supprimer la fiche n° " + id + " ?",
                        "Suppression", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                try { gestion.supprimer(type, id); actualiser(); vider(); }
                catch (Erreur erreur) { alerte(erreur); }
            });
            table.getSelectionModel().addListSelectionListener(e -> {
                int i = table.getSelectedRow();
                if (e.getValueIsAdjusting() || i < 0) return;
                id = (int) table.getValueAt(i, 0);
                numero.setText("Modifier la fiche n° " + id);
                supprimer.setVisible(true);
                nouveau.setText("Nouveau");
                sauver.setText("Modifier");
                a.setText(table.getValueAt(i, 1).toString());
                b.setText(table.getValueAt(i, 2).toString());
                c.setText(table.getValueAt(i, 3).toString());
                if (!client) detenteur.setSelectedItem(table.getValueAt(i, 4));
            });
            filtre.addActionListener(e -> afficher());
            recherche.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { afficher(); }
                public void removeUpdate(DocumentEvent e) { afficher(); }
                public void changedUpdate(DocumentEvent e) { afficher(); }
            });
        }

        void alerte(Erreur e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Vérification", JOptionPane.WARNING_MESSAGE);
        }

        void vider() {
            table.clearSelection();
            id = 0;
            numero.setText(client ? "Nouveau client" : "Nouvel équipement");
            a.setText(""); b.setText(""); c.setText("");
            sauver.setText(client ? "Ajouter le client" : "Ajouter le matériel");
            supprimer.setVisible(false);
            nouveau.setText("Effacer");
            if (!client) detenteur.setSelectedIndex(0);
        }

        void afficher() {
            table.clearSelection();
            modele.setRowCount(0);
            String mot = recherche.getText().strip().toLowerCase(Locale.ROOT);
            gestion.parcourir(type, f -> {
                Object[] ligne;
                if (f instanceof Client cl) ligne = new Object[]{cl.id, cl.nom, cl.prenom, cl.cin};
                else {
                    Equipement eq = (Equipement) f;
                    int choix = filtre.getSelectedIndex();
                    if ((choix == 1 && eq.clientId != 0) || (choix == 2 && eq.clientId == 0)) return;
                    Object nom = "Disponible";
                    for (int i = 1; i < detenteur.getItemCount(); i++) {
                        Client cl = (Client) detenteur.getItemAt(i);
                        if (cl.id == eq.clientId) { nom = cl; break; }
                    }
                    ligne = new Object[]{eq.id, eq.serie, eq.categorie, eq.designation, nom};
                }
                for (Object valeur : ligne) {
                    if (valeur.toString().toLowerCase(Locale.ROOT).contains(mot)) {
                        modele.addRow(ligne);
                        break;
                    }
                }
            });
        }
    }
}





