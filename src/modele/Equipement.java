package modele;

import java.util.Locale;

public final class Equipement extends Fiche {
    public final String serie, categorie, designation;
    public final int clientId; // 0 si disponible

    public Equipement(int id, String serie, String categorie, String designation, int clientId) {
        super(id);
        this.serie = obligatoire(serie, "Numéro de série").toUpperCase(Locale.ROOT);
        this.categorie = obligatoire(categorie, "Catégorie");
        this.designation = obligatoire(designation, "Désignation");
        this.clientId = clientId;
    }
    @Override public String cle() { return serie; }
    @Override public String[] champs() {
        return new String[]{serie, categorie, designation, String.valueOf(clientId)};
    }
}
