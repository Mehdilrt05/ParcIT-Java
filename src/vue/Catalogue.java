package vue;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.nio.file.*;
import java.util.Locale;
import static vue.Style.*;

class Catalogue extends JPanel {
    final DefaultTableModel lignes = new DefaultTableModel(new String[]{"Catégorie","Modèle"},0) {
        public boolean isCellEditable(int i,int j){return false;}
    };
    final JTable table = new JTable(lignes);
    final JComboBox<String> categorie = new JComboBox<>();
    final JTextField recherche = new JTextField(16);
    final JLabel nombre = new JLabel();
    final TableRowSorter<DefaultTableModel> tri = new TableRowSorter<>(lignes);
    final JSpinner quantite = new JSpinner(new SpinnerNumberModel(1,1,500,1));

    Catalogue(stockage.Gestion gestion,Runnable apres) {
        super(new BorderLayout(0,18));
        setBackground(BLANC);
        setBorder(BorderFactory.createEmptyBorder(26,26,26,26));
        JLabel titre = new JLabel("Catalogue");
        titre.setFont(police(26,true));
        titre.setForeground(ENCRE);
        panneau(this,BorderLayout.NORTH,titre,new JLabel("Rechercher"),recherche,categorie,nombre);
        champ(recherche);
        categorie.addItem("Toutes les catégories");
        java.util.Set<String> types = new java.util.TreeSet<>();
        try {
            for(String ligne : Files.readAllLines(Path.of("catalogue","modeles.tsv"))) {
                String[] champs = ligne.split("\\t",2);
                if(champs.length==2) { lignes.addRow(champs); types.add(champs[0]); }
            }
        } catch(java.io.IOException e) { nombre.setText("Catalogue absent"); }
        types.forEach(categorie::addItem);
        tableau(table);
        table.setRowSorter(tri);
        table.getColumnModel().getColumn(0).setMinWidth(175);
        table.getColumnModel().getColumn(0).setMaxWidth(200);
        table.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(table));
        JButton ajouter = new JButton("Ajouter au parc");
        bouton(ajouter,BLEU,BLANC);
        panneau(this,BorderLayout.SOUTH,new JLabel("Quantité par modèle"),quantite,ajouter);
        categorie.addActionListener(e -> filtrer());
        recherche.getDocument().addDocumentListener(new DocumentListener(){
            public void changedUpdate(DocumentEvent e){filtrer();}
            public void insertUpdate(DocumentEvent e){filtrer();}
            public void removeUpdate(DocumentEvent e){filtrer();}
        });
        filtrer();
        ajouter.addActionListener(e -> {
            try {
                quantite.commitEdit();
                int q = (int)quantite.getValue();
                int[] ids = table.getSelectedRows();
                if(ids.length==0 || ids.length*q>500) throw new modele.Erreur("Sélectionnez de 1 à 500 appareils par lot.");
                String[][] lot = new String[ids.length][2];
                for(int i=0;i<ids.length;i++) for(int j=0;j<2;j++) lot[i][j]=(String)table.getValueAt(ids[i],j);
                if(JOptionPane.showConfirmDialog(this,"Ajouter "+(ids.length*q)+" appareil(s) disponibles avec des codes internes INV- ?",
                    "Import du catalogue",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
                gestion.importer(lot,q);
                table.clearSelection();
                quantite.setValue(1);
                apres.run();
            } catch(java.text.ParseException | modele.Erreur ex) { JOptionPane.showMessageDialog(this,ex.getMessage()); }
        });
    }

    static void panneau(JPanel parent,String position,JComponent... elements) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        p.setOpaque(false);
        for(JComponent c:elements) p.add(c);
        parent.add(p,position);
    }

    void filtrer(){
        String mot=recherche.getText().strip().toLowerCase(Locale.ROOT);
        table.clearSelection();
        tri.setRowFilter(new RowFilter<DefaultTableModel,Integer>(){
            public boolean include(Entry<? extends DefaultTableModel,? extends Integer> e){
                return (categorie.getSelectedIndex()==0 || e.getStringValue(0).equals(categorie.getSelectedItem()))
                    && e.getStringValue(1).toLowerCase(Locale.ROOT).contains(mot);
            }
        });
        if(lignes.getRowCount()>0) nombre.setText(table.getRowCount()+" modèles");
    }
}

