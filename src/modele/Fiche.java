package modele;

public abstract class Fiche {
    public final int id;
    protected Fiche(int id) {
        if (id < 0) throw new Erreur("Identifiant invalide.");
        this.id = id; // 0 désigne une création
    }
    protected String obligatoire(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) throw new Erreur(champ + " obligatoire.");
        return valeur.strip();
    }
    public abstract String cle();
    public abstract String[] champs();
}
