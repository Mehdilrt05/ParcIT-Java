package modele;

import java.util.Locale;

public final class Client extends Fiche {
    public final String nom, prenom, cin;

    public Client(int id, String nom, String prenom, String cin) {
        super(id);
        this.nom = obligatoire(nom, "Nom");
        this.prenom = obligatoire(prenom, "Prénom");
        this.cin = obligatoire(cin, "CIN").replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        if (!this.cin.matches("[A-Z0-9]+")) throw new Erreur("CIN attendue en lettres et chiffres.");
    }
    @Override public String cle() { return cin; }
    @Override public String[] champs() { return new String[]{nom, prenom, cin}; }
    @Override public String toString() { return "N° " + id + " · " + prenom + " " + nom; }
}
