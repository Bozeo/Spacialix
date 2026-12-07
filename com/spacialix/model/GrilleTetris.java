package com.spacialix.model;

import com.badlogic.gdx.graphics.Color;

/**
 * Modele logique de la grille Tetris renversee avec chute de gauche a droite.
 * - col = 0 : bord gauche (spawn)
 * - col = nbColonnes - 1 : bord droit (fond de chute)
 * - ligne = 0 : bas de la zone (repere LibGDX)
 */
public class GrilleTetris {

    private final int nbColonnes; // Axe horizontal gauche -> droite (sens de chute)
    private final int nbLignes;   // Axe vertical bas -> haut
    private final Color[][] cases;

    public GrilleTetris(int nbColonnes, int nbLignes) {
        if (nbColonnes <= 0 || nbLignes <= 0) {
            throw new IllegalArgumentException("Les dimensions de la grille doivent etre positives.");
        }
        this.nbColonnes = nbColonnes;
        this.nbLignes = nbLignes;
        this.cases = new Color[nbColonnes][nbLignes];
    }

    /**
     * Construit une grille en deduisant le nombre de colonnes et de lignes
     * a partir des dimensions pixels de la zone plateau et de la taille d'une tuile.
     */
    public static GrilleTetris depuisZone(ZoneInterface zonePlateau, float tailleTuile) {
        if (zonePlateau == null || tailleTuile <= 0f) {
            return new GrilleTetris(18, 18);
        }
        int cols = Math.max(1, Math.round(zonePlateau.getLargeur() / tailleTuile));
        int lignes = Math.max(1, Math.round(zonePlateau.getHauteur() / tailleTuile));
        return new GrilleTetris(cols, lignes);
    }

    public int getNbColonnes() {
        return this.nbColonnes;
    }

    public int getNbLignes() {
        return this.nbLignes;
    }

    public boolean estDansGrille(int col, int ligne) {
        return col >= 0 && col < this.nbColonnes && ligne >= 0 && ligne < this.nbLignes;
    }

    /**
     * Retourne true si la case est hors limites ou deja occupee par un bloc fixe.
     */
    public boolean estOccupee(int col, int ligne) {
        return !estDansGrille(col, ligne) || this.cases[col][ligne] != null;
    }

    public Color getCouleurCase(int col, int ligne) {
        if (!estDansGrille(col, ligne)) {
            return null;
        }
        return this.cases[col][ligne];
    }

    public void setCase(int col, int ligne, Color couleur) {
        if (estDansGrille(col, ligne)) {
            this.cases[col][ligne] = couleur;
        }
    }

    public void viderCase(int col, int ligne) {
        setCase(col, ligne, null);
    }

    public void effacerTout() {
        for (int c = 0; c < this.nbColonnes; c++) {
            for (int l = 0; l < this.nbLignes; l++) {
                this.cases[c][l] = null;
            }
        }
    }

    /**
     * Verifie si une colonne verticale (de bas en haut) est entierement pleine.
     */
    public boolean estColonnePleine(int col) {
        if (col < 0 || col >= this.nbColonnes) {
            return false;
        }
        for (int ligne = 0; ligne < this.nbLignes; ligne++) {
            if (this.cases[col][ligne] == null) {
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
                // On re-teste le meme index 'col' car une nouvelle colonne vient d'arriver de la gauche
                col++;
            }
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
            this.cases[0][l] = null;
        }
    }
}
