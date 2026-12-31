package stockage;

import modele.Fiche;
import java.util.function.Consumer;

public interface Gestion {
    String CLIENT = "client", MATERIEL = "materiel";
    int importer(String[][] modeles, int quantite);
    int enregistrer(Fiche fiche);
    void supprimer(String type, int id);
    void parcourir(String type, Consumer<Fiche> action);
}

