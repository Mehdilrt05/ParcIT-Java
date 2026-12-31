package vue;

import javax.swing.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import static javax.swing.BorderFactory.*;

final class Style {
    static final Color BLEU=new Color(0x243D94), PALE=new Color(0xE1E6F8);
    static final Color ENCRE = new Color(0x101C44), VERT = new Color(0x253F99),
        FOND = new Color(0xFFFFFF), GRIS = new Color(0x50667C), BLANC = Color.WHITE,
        TRAIT = new Color(0xD8E2EB);

    static Font police(int taille, boolean gras) {
        return new Font("Segoe UI", gras ? Font.BOLD : Font.PLAIN, taille);
    }

    static void navigation(JTabbedPane tabs) {
        tabs.setTabPlacement(JTabbedPane.LEFT);
        tabs.setBackground(BLANC);
        tabs.setUI(new BasicTabbedPaneUI(){
            protected void installDefaults(){
                super.installDefaults();
                tabAreaInsets=new Insets(0,118,0,0);
                selectedTabPadInsets=new Insets(0,0,0,0);
                contentBorderInsets=new Insets(0,0,0,0);
            }
            protected int calculateTabWidth(int p,int i,FontMetrics m){return 184;}
            protected int calculateTabHeight(int p,int i,int h){return 54;}
            protected void paintContentBorder(Graphics g,int p,int i){}
            public void paint(Graphics g,JComponent c){
                g.setColor(new Color(0xF6F8FD)); g.fillRect(0,0,184,c.getHeight());
                g.setColor(ENCRE); g.setFont(police(26,true)); g.drawString("ParcIT",24,51);
                g.setColor(BLEU); g.setFont(police(13,false)); g.drawString("Gestion du matériel",24,76);
                super.paint(g,c);
            }
            protected void paintTab(Graphics g,int p,Rectangle[] r,int i,Rectangle a,Rectangle b){
                Rectangle box=r[i];
                Graphics2D d=(Graphics2D)g.create();
                d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int y=box.y+27;
                boolean actif=tabs.getSelectedIndex()==i;
                if(actif){
                    d.setColor(PALE);d.fillRoundRect(10,box.y+4,164,46,18,18);
                    d.setColor(BLEU);d.fillRoundRect(0,y-14,4,28,4,4);
                }
                d.setColor(actif?BLEU:GRIS);d.setFont(police(15,actif));
                d.drawString(tabs.getTitleAt(i).trim(),52,y+5);
                d.setStroke(new BasicStroke(2));
                if(i==0)for(int k=0;k<4;k++)d.fillRoundRect(24+k%2*10,y-9+k/2*10,8,8,3,3);
                if(i==1){d.drawOval(28,y-9,8,8);d.drawArc(24,y+2,16,13,0,180);}
                if(i==2){d.drawRoundRect(23,y-8,19,13,4,4);d.drawLine(28,y+9,37,y+9);}
                if(i==3){d.drawRect(24,y-8,16,16);d.drawLine(29,y-8,29,y+8);}
                d.dispose();
            }
        });
    }
    static void champ(JTextField t) {
        t.setFont(police(14,false));
        t.setForeground(ENCRE);
        t.setBorder(createCompoundBorder(createLineBorder(TRAIT),createEmptyBorder(6,10,6,10)));
        t.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { bord(VERT); }
            public void focusLost(FocusEvent e) { bord(TRAIT); }
            void bord(Color c) { t.setBorder(createCompoundBorder(createLineBorder(c),createEmptyBorder(6,10,6,10))); }
        });
    }

    static void bouton(JButton b, Color fond, Color texte) {
        b.setUI(new BasicButtonUI() {
            public void update(Graphics g,JComponent c) {
                g.setColor(b.getModel().isRollover() ? fond.darker() : fond);
                g.fillRoundRect(0,0,c.getWidth(),c.getHeight(),28,28);
                paint(g,c);
                if (b.hasFocus()) {
                    g.setColor(texte);
                    g.drawRoundRect(3,3,c.getWidth()-7,c.getHeight()-7,8,8);
                }
            }
        });
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setBorder(createEmptyBorder(9,10,9,10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setForeground(texte);
        b.setFont(police(14,true));
    }

    static void tableau(JTable t) {
        t.setRowHeight(44);
        t.setFont(police(14,false));
        t.setForeground(ENCRE);
        t.setSelectionForeground(ENCRE);
        t.setSelectionBackground(new Color(0xDBE4FF));
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0,0));
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table,Object valeur,boolean choisi,boolean focus,int i,int j) {
                super.getTableCellRendererComponent(table,valeur,choisi,focus,i,j);
                setBorder(createEmptyBorder(0,10,0,5));
                setBackground(table.isRowSelected(i) ? table.getSelectionBackground() :
                    (i%2==0 ? BLANC : new Color(0xF6F8FD)));
                setForeground(j==4 && "Disponible".equals(valeur) ? VERT : ENCRE);
                setFont(police(14,j==1));
                setToolTipText(valeur.toString());
                return this;
            }
        });
        t.getTableHeader().setPreferredSize(new Dimension(0,40));
        t.getTableHeader().setDefaultRenderer((table,v,s,f,i,j)->{
            JLabel l = new JLabel(v.toString());
            l.setOpaque(true);
            l.setBackground(new Color(0xEDF1FC));
            l.setForeground(GRIS);
            l.setFont(police(13,true));
            l.setBorder(createEmptyBorder(0,10,0,0));
            return l;
        });
    }
}



