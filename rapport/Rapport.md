# Sujet 20 — Gestion des équipements informatiques

## Introduction
Un responsable de parc doit retrouver le détenteur d’un ordinateur à partir de son numéro de série, ou savoir quels appareils sont disponibles avant une nouvelle affectation. Nous proposons une application de bureau monoposte pour centraliser ces informations.

## Analyse du besoin
Le responsable enregistre le nom, le prénom et le numéro de carte nationale (CIN) du client. L’application attribue un numéro interne permanent. Deux clients homonymes peuvent ainsi être distingués. La CIN sert à éviter les doubles inscriptions. Elle peut être corrigée sans modifier les affectations.

Chaque équipement possède un numéro de série unique, une catégorie et une désignation. Un équipement sans client est disponible. Pour le confier à un client, le responsable choisit ce dernier dans le formulaire. Au retour, il retire l’affectation. Un client peut détenir plusieurs équipements. La suppression du client exige leur restitution ou leur réaffectation préalable.

## Conception UML
~~~mermaid
classDiagram
class Fiche {
  <<abstract>>
  +int id
  +cle() String
  +champs() String[]
}
class Client {
  +String nom
  +String prenom
  +String cin
  +cle() String
  +champs() String[]
}
class Equipement {
  +String serie
  +String categorie
  +String designation
  +int clientId
  +cle() String
  +champs() String[]
}
class Gestion {
  <<interface>>
  +enregistrer(Fiche) int
  +supprimer(String, int)
  +parcourir(String, Consumer)
}
class Registre {
  -Properties donnees
  -sauver(Properties)
}
Fiche <|-- Client
Fiche <|-- Equipement
Client "0..1" <-- "0..*" Equipement : confié à
Gestion <|.. Registre
Fenetre --> Gestion
Registre ..> Fiche
~~~

Les deux fiches partagent leur identifiant. La méthode cle() fournit la CIN pour un client et la série pour un équipement. Le registre peut donc contrôler les doublons avec le même algorithme. Les clés et les compteurs sont enregistrés dans un fichier local. Les tableaux de l’interface servent uniquement à afficher les résultats.

## Utilisation et captures

Les captures présentent des données fictives issues du programme de test.

![Tableau de bord](accueil.png)

Au démarrage, les trois compteurs ouvrent les fiches correspondantes. Le graphique représente les ordinateurs, écrans et autres matériels. Les chiffres sont recalculés après chaque enregistrement et suppression, indépendamment des filtres.

![Catalogue hors ligne](catalogue.png)

Le catalogue local est alimenté par [PC Part Dataset](https://github.com/docyx/pc-part-dataset) et [DummyJSON](https://dummyjson.com/products?limit=0) pour les exemples de portables et tablettes. La sélection multiple et la quantité permettent de créer plusieurs fiches avec des codes internes uniques. Seuls les appareils ajoutés figurent dans les compteurs.

![Sélection d’une fiche client et saisie de la CIN](clients.png)

La sélection de la ligne ouvre la fiche en modification. Le numéro 2 est conservé même si le nom change. Le bouton Nouveau permet de revenir à la création sans choisir de numéro.

![Équipements disponibles et affectés](parc.png)

Le portable PC-047 est confié à Lina Exemple. L’écran EC-125 reste disponible. Pour enregistrer un retour, on sélectionne le matériel, puis « Disponible » dans le champ d’affectation et enfin « Modifier ». La recherche par série peut être combinée au filtre de disponibilité.

## Vérification

Les tests utilisent un fichier temporaire. Après suppression du premier client et réouverture, la création suivante produit le numéro 2. Les essais vérifient également le refus d’une CIN vide ou en double, d’une série déjà utilisée, d’une affectation vers un client inconnu et de la suppression d’un client encore détenteur de matériel. La recherche par CIN et le filtre de disponibilité sont contrôlés dans Swing.

## Conclusion

Le registre répond à deux questions quotidiennes du responsable du parc. Il permet de retrouver le détenteur actuel d’un appareil et de repérer le matériel disponible. La séparation entre les classes métier, le registre et Swing permet de faire évoluer le stockage sans réécrire les formulaires. La version actuelle est prévue pour un seul poste et ne conserve pas l’historique des prêts. Une évolution possible serait d’enregistrer les dates de remise et de retour.


