# Gestion des équipements informatiques

Sous Windows, double-cliquer sur Lancer.bat. Un JDK 17 ou plus récent est nécessaire. Le lanceur cherche JAVA_HOME, le JDK fourni avec Android Studio puis le PATH.

Depuis Accueil, cliquer sur un compteur pour ouvrir les fiches correspondantes.

1. Dans Clients, saisir un nom, un prénom et une CIN fictive, puis cliquer sur « Ajouter le client ».
2. Dans Équipements, saisir la série, la catégorie et la désignation. Sélectionner un client ou laisser Disponible.
3. Pour modifier ou supprimer, sélectionner la ligne. Pour restituer, choisir Disponible puis Modifier.

Le fichier %USERPROFILE%\.parc-java\parc.properties est créé au premier enregistrement. Le registre est local, sans chiffrement. Utiliser des données fictives pour la démonstration et ne pas joindre le fichier de données au rendu. Les caractères de la CIN sont contrôlés, son authenticité ne l’est pas.

## Tests avec un JDK dans le PATH

~~~bat
javac --release 17 -encoding UTF-8 -d build -sourcepath src src\Main.java tests\Verification.java
java -cp build Verification
~~~

Le test remplace les quatre captures de démonstration dans rapport. Le diagramme de Rapport.md se lit dans une visionneuse Markdown compatible Mermaid. Avant le dépôt, ajouter les noms du binôme et préciser la répartition réelle des tâches.



## Catalogue
Depuis Accueil, choisir Ajouter du matériel. Sélection multiple avec Ctrl ou Maj. Quantité par modèle, maximum 500 unités par lot. Chaque ajout crée de nouveaux exemplaires avec un code INV- modifiable.
Le fichier catalogue/modeles.tsv est chargé au lancement depuis la racine du projet. Sources : https://github.com/docyx/pc-part-dataset et https://dummyjson.com/products?limit=0 (portables et tablettes de démonstration). Pour renouveler le catalogue, exécuter catalogue/actualiser.ps1 avec PowerShell puis rouvrir le programme.

## Travailler en équipe

Pour contribuer depuis le lien public, cliquer sur Fork puis Create fork. Utiliser le bouton Code de votre copie pour la cloner dans VS Code. Les collaborateurs invités peuvent cloner directement le dépôt principal. Ouvrir la racine du dossier et lancer Lancer.bat sous Windows. Chaque membre dispose de son propre registre local. Le catalogue est partagé avec le code, les clients et les affectations restent sur chaque ordinateur.

Pour une modification, partir de main à jour et créer une branche descriptive. Exemple pour le formulaire client.

~~~sh
git switch main
git pull --ff-only
git switch -c formulaire-client
~~~

Après modification et tests, vérifier les fichiers avec git status, puis envoyer la branche.

~~~sh
git add src/vue/Fenetre.java
git commit -m "Améliorer la saisie du client"
git push -u origin formulaire-client
~~~

Sur GitHub, ouvrir une pull request vers Mehdilrt05/ParcIT-Java, branche main pour que le binôme puisse relire les changements avant fusion. Utiliser uniquement des données fictives dans les captures du rapport.

