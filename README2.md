# Spacialix : Moteur de Jeu 2D (LibGDX & Tiled)

Projet de Programmation et Conception Orientée Objet (**SLUF500**, L3 Informatique, Université Côte d'Azur) consistant à développer un moteur de jeu 2D extensible autour d'une variante horizontale du Tetris, renommée **Spacialix**. Les pièces apparaissent à gauche et tombent vers la droite : l'objectif est de compléter des colonnes verticales.

L'architecture repose sur une approche pilotée par les données : le plateau, les zones d'interface ainsi que la forme et la couleur des pièces sont entièrement configurés sur **Tiled** et chargés dynamiquement en Java sans recompiler le code.

## Équipe
- Colomba ANDRÉ (22401265)
- Manuel RAMOS (22401235)
- Marius LINQUÉ—LECOEUR (22408630)

## Dépôt GitHub
Lien vers le dépôt : `https://github.com/Bozeo/Spacialix`

## Prérequis
- Java (JDK 17+ ou la version configurée dans le projet)
- Connexion internet lors du premier lancement (pour le téléchargement des dépendances via Gradle)

## Compilation et exécution

### Option 1 : Via les scripts (recommandé)
- **Windows :** double-cliquez sur `run.bat` (ou lancez `.\run.bat` dans un terminal).
- **Linux / Mac :** exécutez `./run.sh` (faites `chmod +x run.sh` si nécessaire).

### Option 2 : Via Gradle (en ligne de commande)
À la racine du projet (`SpacialixLibGDX`), exécutez :
- **Windows :** `gradlew.bat lwjgl3:run`
- **Linux / Mac :** `./gradlew lwjgl3:run`

### Option 3 : Via Eclipse
1. Importez le dossier racine `SpacialixLibGDX` comme projet Gradle (*File > Import > Gradle > Existing Gradle Project*).
2. Exécutez la classe `Lwjgl3Launcher` (méthode `main`) située dans le module **`lwjgl3`**.

## Commandes du jeu
- **Déplacements :** `[Flèches directionnelles / ZQSD]`
- **Rotation :** `[Touche]`
- **Chute rapide :** `[Touche]`

## Structure du projet
- `core/` : logique principale du moteur de jeu (code Java).
- `lwjgl3/` : lanceur desktop (Windows/Mac/Linux) contenant le `main`.
- `assets/` : ressources du jeu (images, fonds, cartes Tiled `map_spacialix.tmx`, `pieces.tmx`, `blocs.tsx`).

## Enrichir le jeu avec Tiled
Toute la configuration du jeu se trouve dans le dossier `assets/` :
- **`map_spacialix.tmx`** : modification du plateau de jeu et des zones d'interface.
- **`pieces.tmx`** et **`blocs.tsx`** : ajout ou modification des formes et couleurs des pièces.

Les modifications effectuées sur Tiled sont chargées dynamiquement au lancement du jeu, sans avoir à modifier ni recompiler le code Java.
