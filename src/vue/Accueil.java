package vue;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.util.*;
import static vue.Style.*;
import static stockage.Gestion.*;
import modele.*;

final class Accueil extends JPanel {
    final JButton clients = new JButton(), libres = new JButton(), affectes = new JButton();
    final JLabel total = new JLabel("",SwingConstants.CENTER);
    final DefaultTableModel lignes = new DefaultTableModel(new String[]{"Équipement","Catégorie","Code / série","Affectation"},0){
        public boolean isCellEditable(int i,int j){return false;}
    };
    final JTable table = new JTable(lignes);
    final JTextField recherche = new JTextField(16);
    final JComboBox<String> type = new JComboBox<>(), etat = new JComboBox<>(new String[]{"Tous les états","Disponible","Affecté"});
    final stockage.Gestion gestion;
    final int[] parts = new int[3];
    final Color[] couleurs={BLEU,new Color(0xEE882B),new Color(0x1BA872)};
    boolean chargement;

    Accueil(stockage.Gestion gestion,Runnable voirClients,Runnable voirLibres,Runnable voirAffectes,Runnable catalogue) {
        super(new BorderLayout(0,14));
        this.gestion=gestion;
        setBackground(BLANC);
        setBorder(BorderFactory.createEmptyBorder(24,26,20,26));
        JPanel haut = zone(new BorderLayout(0,20));
        JLabel titre = new JLabel("Tableau de bord");
        titre.setFont(police(28,true)); titre.setForeground(ENCRE);
        JPanel entete=zone(new BorderLayout());
        entete.add(titre,BorderLayout.WEST);
        champ(recherche);
        Catalogue.panneau(entete,BorderLayout.EAST,new JLabel("Rechercher"),recherche);
        haut.add(entete,BorderLayout.NORTH);
        JPanel cartes=zone(new GridLayout(1,3,17,0));
        cartes.setPreferredSize(new Dimension(700,162));
        JPanel premiere=carte(BLEU);
        JLabel legende=new JLabel("Total des équipements",SwingConstants.CENTER);
        legende.setForeground(BLANC); legende.setFont(police(16,true));
        total.setFont(police(46,true)); total.setForeground(BLANC);
        premiere.add(legende,BorderLayout.NORTH); premiere.add(total);
        cartes.add(premiere);
        JPanel chiffres=carte(PALE);
        chiffres.setLayout(new GridLayout(3,1,0,3));
        for(JButton b:new JButton[]{clients,libres,affectes}) {
            bouton(b,PALE,BLEU);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            chiffres.add(b);
        }
        cartes.add(chiffres);
        JPanel graphe=carte(PALE);
        JLabel label=new JLabel("Répartition du parc",SwingConstants.CENTER);
        label.setForeground(BLEU); label.setFont(police(16,true));
        graphe.add(label,BorderLayout.NORTH);
        graphe.add(new JPanel(){
            protected void paintComponent(Graphics g){
                Graphics2D d=(Graphics2D)g.create();
                d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int n=parts[0]+parts[1]+parts[2],angle=90, taille=Math.min(getWidth()-116,getHeight()-8);
                if(taille<20)return;
                d.setColor(new Color(0xC4CFED)); d.fillOval(0,5,taille,taille);
                String[] noms={"Ordinateurs","Écrans","Autres"};
                for(int i=0;i<3;i++){
                    int arc=n==0?0:i==2?angle+270:(int)Math.round(parts[i]*360.0/n);
                    d.setColor(couleurs[i]); d.fillArc(0,5,taille,taille,angle,-arc); angle-=arc;
                    int y=20+i*29;
                    d.fillRoundRect(taille+9,y-8,9,9,4,4);
                    d.setColor(ENCRE); d.setFont(police(12,false));
                    d.drawString(noms[i]+"  "+parts[i],taille+23,y);
                }
                d.setColor(PALE); d.fillOval(taille/4,5+taille/4,taille/2,taille/2);
                d.dispose();
            }
        });
        cartes.add(graphe);
        haut.add(cartes);
        JButton ajouter=new JButton("+  Ajouter du matériel");
        bouton(ajouter,BLEU,BLANC);
        ajouter.addActionListener(e->catalogue.run());
        JPanel outils=zone(new BorderLayout());
        Catalogue.panneau(outils,BorderLayout.WEST,new JLabel("Filtrer par"),type,etat);
        type.setPreferredSize(new Dimension(172,34)); etat.setPreferredSize(new Dimension(134,34));
        outils.add(ajouter,BorderLayout.EAST);
        haut.add(outils,BorderLayout.SOUTH);
        add(haut,BorderLayout.NORTH);
        tableau(table); table.setRowHeight(55);
        table.getColumnModel().getColumn(0).setPreferredWidth(160);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll=new JScrollPane(table);
        scroll.setBorder(null); scroll.getViewport().setBackground(BLANC);
        add(scroll);
        clients.addActionListener(e->voirClients.run());
        libres.addActionListener(e->voirLibres.run());
        affectes.addActionListener(e->voirAffectes.run());
        type.addActionListener(e->filtrer()); etat.addActionListener(e->filtrer());
        recherche.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void changedUpdate(javax.swing.event.DocumentEvent e){filtrer();}
            public void insertUpdate(javax.swing.event.DocumentEvent e){filtrer();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){filtrer();}
        });
    }

    JPanel zone(LayoutManager layout){ JPanel p=new JPanel(layout); p.setOpaque(false);return p; }
    JPanel carte(Color couleur){
        JPanel p=new JPanel(new BorderLayout()){
            protected void paintComponent(Graphics g){
                Graphics2D d=(Graphics2D)g.create();
                d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                d.setColor(couleur); d.fillRoundRect(0,0,getWidth(),getHeight(),38,38);
                if(couleur==BLEU){
                    d.setColor(new Color(255,255,255,38));
                    d.fillOval(getWidth()-100,getHeight()-81,120,120); d.fillOval(-20,-60,115,105);
                }
                d.dispose();
            }
        };
        p.setOpaque(false);p.setBorder(BorderFactory.createEmptyBorder(18,13,12,13));return p;
    }

    void actualiser(int nb,int disponibles,int attribues){
        total.setText(""+(disponibles+attribues));
        clients.setText("Clients      "+nb);
        libres.setText("Disponibles      "+disponibles);
        affectes.setText("Affectés      "+attribues);
        chargement=true;
        Arrays.fill(parts,0);
        Map<Integer,String> noms=new HashMap<>();
        gestion.parcourir(CLIENT,f->noms.put(f.id,f.toString()));
        Set<String> categories=new TreeSet<>();
        lignes.setRowCount(0);
        gestion.parcourir(MATERIEL,f->{
            Equipement e=(Equipement)f;
            categories.add(e.categorie);
            String cat=e.categorie.toLowerCase(Locale.ROOT);
            parts[cat.matches(".*(portable|ordinateur|laptop|^pc$).*")?0:cat.matches(".*(écran|ecran|moniteur).*")?1:2]++;
            lignes.addRow(new Object[]{e.designation,e.categorie,e.serie,noms.getOrDefault(e.clientId,"Disponible")});
        });
        type.removeAllItems(); type.addItem("Toutes les catégories"); categories.forEach(type::addItem);
        chargement=false; filtrer(); repaint();
    }

    void filtrer(){
        if(chargement)return;
        String mot=recherche.getText().strip().toLowerCase(Locale.ROOT);
        TableRowSorter<DefaultTableModel> tri=new TableRowSorter<>(lignes);
        tri.setRowFilter(new RowFilter<DefaultTableModel,Integer>(){
            public boolean include(Entry<? extends DefaultTableModel,? extends Integer> e){
                if(type.getSelectedIndex()>0 && !type.getSelectedItem().equals(e.getValue(1))) return false;
                boolean libre=e.getValue(3).equals("Disponible");
                if(etat.getSelectedIndex()==1&&!libre || etat.getSelectedIndex()==2&&libre)return false;
                for(int i=0;i<4;i++)if(e.getStringValue(i).toLowerCase(Locale.ROOT).contains(mot))return true;
                return false;
            }
        });
        table.setRowSorter(tri);
    }
}
