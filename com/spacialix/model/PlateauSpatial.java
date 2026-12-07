package com.spacialix.model;

import com.spacialix.observer.Observable;

/**
 * Modele logique principal du plateau Tetris renverse (chute de gauche a droite).
 * - col = 0 : bord gauche (apparition des pieces)
 * - col = nbColonnes - 1 : bord droit (fond de chute)
 * - ligne = 0 : bas de la zone
 */
public class PlateauSpatial extends Observable {

    private final int nbColonnes; // Axe horizontal gauche -> droite (sens de chute)
    private final int nbLignes;   // Axe vertical bas -> haut
    private final int[][] cases;  // 0 = case vide, > 0 = identifiant de type/couleur de bloc
    private int score;
    private boolean partieTerminee;

    /**
     * Construit un plateau spatial avec des dimensions donnees.
     *
     * @param nbColonnes nombre de colonnes (axe horizontal)
     * @param nbLignes   nombre de lignes (axe vertical)
     */
    public PlateauSpatial(int nbColonnes, int nbLignes) {
        super();
        if (nbColonnes <= 0 || nbLignes <= 0) {
            throw new IllegalArgumentException("Les dimensions du plateau doivent etre positives.");
        }
        this.nbColonnes = nbColonnes;
        this.nbLignes = nbLignes;
        this.cases = new int[nbColonnes][nbLignes];
        this.score = 0;
        this.partieTerminee = false;
    }

    /**
     * Construit un plateau en deduisant le nombre de colonnes et de lignes
     * a partir des dimensions pixels de la zone plateau et de la taille d'une tuile.
     * (Remplace la methode static depuisZone pour respecter la contrainte zero static).
     *
     * @param zonePlateau zone rectangulaire extraite du fichier TMX
     * @param tailleTuile taille en pixels d'une case
     */
    public PlateauSpatial(ZoneInterface zonePlateau, float tailleTuile) {
        this(
            (zonePlateau == null || tailleTuile <= 0f) ? 18 : Math.max(1, Math.round(zonePlateau.getLargeur() / tailleTuile)),
            (zonePlateau == null || tailleTuile <= 0f) ? 18 : Math.max(1, Math.round(zonePlateau.getHauteur() / tailleTuile))
        );
    }

    public int getNbColonnes() {
        return this.nbColonnes;
    }

    public int getNbLignes() {
        return this.nbLignes;
    }

    public int getScore() {
        return this.score;
    }

    public void ajouterPoints(int points) {
        if (points > 0) {
            this.score += points;
            this.notifyObservers();
        }
    }
    
    public boolean isPartieTerminee() {
        return this.partieTerminee;
    }

    public void setPartieTerminee(boolean partieTerminee) {
        this.partieTerminee = partieTerminee;
        this.notifyObservers();
    }

    public boolean estDansGrille(int col, int ligne) {
        return col >= 0 && col < this.nbColonnes && ligne >= 0 && ligne < this.nbLignes;
    }

    /**
     * Retourne true si la case est hors limites ou deja occupee par un bloc fixe.
     */
    public boolean estOccupee(int col, int ligne) {
        return !estDansGrille(col, ligne) || this.cases[col][ligne] != 0;
    }

    public int getValeurCase(int col, int ligne) {
        if (!estDansGrille(col, ligne)) {
            return 0;
        }
        return this.cases[col][ligne];
    }

    public void setCase(int col, int ligne, int typeBloc) {
        if (estDansGrille(col, ligne)) {
            this.cases[col][ligne] = typeBloc;
            this.notifyObservers();
        }
    }

    public void viderCase(int col, int ligne) {
        setCase(col, ligne, 0);
    }

    public void effacerTout() {
        for (int c = 0; c < this.nbColonnes; c++) {
            for (int l = 0; l < this.nbLignes; l++) {
                this.cases[c][l] = 0;
            }
        }
        this.score = 0;
        this.notifyObservers();
        this.partieTerminee = false;
    }

    /**
     * Verifie si une colonne verticale (de bas en haut) est entierement pleine.
     */
    public boolean estColonnePleine(int col) {
        if (col < 0 || col >= this.nbColonnes) {
            return false;
        }
        for (int ligne = 0; ligne < this.nbLignes; ligne++) {
            if (this.cases[col][ligne] == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Supprime toutes les colonnes pleines et decale les colonnes situees a gauche
     * vers la droite (sens de chute).
     *
     * @return le nombre de colonnes supprimees (utile pour le score)
     */
    public int nettoyerColonnesPleines() {
        int colonnesEffacees = 0;

        for (int col = this.nbColonnes - 1; col >= 0; col--) {
            if (estColonnePleine(col)) {
                supprimerColonneEtDecaler(col);
                colonnesEffacees++;
                col++;
            }
        }

        if (colonnesEffacees > 0) {
            this.notifyObservers();
        }
        return colonnesEffacees;
    }

    private void supprimerColonneEtDecaler(int colSupprimee) {
        for (int c = colSupprimee; c > 0; c--) {
            for (int l = 0; l < this.nbLignes; l++) {
                this.cases[c][l] = this.cases[c - 1][l];
            }
        }
        for (int l = 0; l < this.nbLignes; l++) {
            this.cases[0][l] = 0;
        }
    }
}
