package stockage;

import modele.*;
import java.nio.file.*;
import java.io.*;
import java.util.Properties;
import java.util.function.Consumer;

public class Registre implements Gestion {
    private final Path fichier;
    private Properties donnees = new Properties();

    public Registre(Path fichier) throws IOException {
        this.fichier = fichier.toAbsolutePath();
        if (!Files.notExists(this.fichier)) {
            try (InputStream flux = Files.newInputStream(this.fichier)) { donnees.load(flux); }
        }
    }

    private String prefixe(String type, int id) { return type + "." + id + "."; }
    private boolean existe(String type, int id) {
        return donnees.containsKey(prefixe(type, id) + 0);
    }

    @Override public void parcourir(String type, Consumer<Fiche> action) {
        int dernier = Integer.parseInt(donnees.getProperty(type, "0"));
        for (int i = 1; i <= dernier; i++) {
            if (!existe(type, i)) continue;
            String p = prefixe(type, i);
            String a = donnees.getProperty(p + 0), b = donnees.getProperty(p + 1);
            String c = donnees.getProperty(p + 2);
            if (type.equals(CLIENT)) action.accept(new Client(i, a, b, c));
            else action.accept(new Equipement(i, a, b, c, Integer.parseInt(donnees.getProperty(p + 3))));
        }
    }

    @Override public int enregistrer(Fiche fiche) {
        String type = fiche instanceof Client ? CLIENT : MATERIEL;
        if (fiche.id != 0 && !existe(type, fiche.id)) throw new Erreur("Fiche introuvable.");
        if (fiche instanceof Equipement e && e.clientId != 0 && !existe(CLIENT, e.clientId))
            throw new Erreur("Client introuvable.");
        parcourir(type, autre -> {
            if (autre.id != fiche.id && autre.cle().equals(fiche.cle()))
                throw new Erreur(type.equals(CLIENT) ? "CIN déjà enregistrée." : "Série déjà enregistrée.");
        });
        Properties copie = (Properties) donnees.clone();
        int id = fiche.id;
        if (id == 0) {
            // Le compteur reste enregistré même après suppression du dernier client.
            id = Math.incrementExact(Integer.parseInt(copie.getProperty(type, "0")));
            copie.setProperty(type, String.valueOf(id));
        }
        String[] valeurs = fiche.champs();
        for (int i = 0; i < valeurs.length; i++) copie.setProperty(prefixe(type, id) + i, valeurs[i]);
        sauver(copie);
        return id;
    }

    @Override public void supprimer(String type, int id) {
        if (!existe(type, id)) throw new Erreur("Sélectionnez une ligne.");
        if (type.equals(CLIENT)) parcourir(MATERIEL, f -> {
            if (((Equipement) f).clientId == id)
                throw new Erreur("Retirez ou transférez les équipements de ce client avant sa suppression.");
        });
        Properties copie = (Properties) donnees.clone();
        copie.keySet().removeIf(k -> k.toString().startsWith(prefixe(type, id)));
        sauver(copie);
    }

    // Tout le lot est validé avant une seule écriture sur disque.
    @Override public int importer(String[][] modeles, int quantite) {
        long taille = (long) modeles.length * quantite;
        if (taille < 1 || taille > 500) throw new Erreur("Choisissez entre 1 et 500 appareils par lot.");
        Properties copie = (Properties) donnees.clone();
        int id = Integer.parseInt(copie.getProperty(MATERIEL,"0"));
        java.util.Set<String> codes = new java.util.HashSet<>();
        parcourir(MATERIEL, f -> codes.add(f.cle()));
        for (String[] modele : modeles) {
            for (int i=0;i<quantite;i++) {
                id = Math.incrementExact(id);
                String code = "INV-" + String.format(java.util.Locale.ROOT,"%06d",id);
                while (!codes.add(code)) code += "A";
                Equipement e = new Equipement(id,code,modele[0],modele[1],0);
                String[] champs = e.champs();
                for (int j=0;j<champs.length;j++) copie.setProperty(prefixe(MATERIEL,id)+j,champs[j]);
            }
        }
        copie.setProperty(MATERIEL,Integer.toString(id));
        sauver(copie);
        return (int) taille;
    }
    private void sauver(Properties copie) {
        try {
            Path tmp = Files.createTempFile(fichier.getParent(), "parc", ".tmp");
            try {
                try (OutputStream sortie = Files.newOutputStream(tmp)) { copie.store(sortie, "Parc informatique"); }
                Files.move(tmp, fichier, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                donnees = copie;
            } finally { Files.deleteIfExists(tmp); }
        } catch (IOException e) { throw new Erreur("Enregistrement impossible. Vérifiez le dossier et les droits d’écriture."); }
    }
}

