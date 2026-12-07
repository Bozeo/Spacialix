package com.spacialix.model;

/**
 * Représente une pièce issue de piece.txt.
 * (col, ligne) indique la position du coin inférieur gauche de la matrice sur la grille.
 */
public class PieceTetris {

    private final int[][] forme;
    private int col;
    private int ligne;

    public PieceTetris(int[][] forme, int colDepart, int ligneDepart) {
        if (forme == null || forme.length == 0 || forme[0].length == 0) {
            throw new IllegalArgumentException("La forme d'une pièce ne peut pas être vide.");
        }
        this.forme = copierMatrice(forme);
        this.col = colDepart;
        this.ligne = ligneDepart;
    }

    public int[][] getForme() {
        return copierMatrice(this.forme);
    }

    public int getCol() {
        return this.col;
    }

    public int getLigne() {
        return this.ligne;
    }

    public void setPosition(int col, int ligne) {
        this.col = col;
        this.ligne = ligne;
    }

    public void deplacer(int deltaCol, int deltaLigne) {
        this.col += deltaCol;
        this.ligne += deltaLigne;
    }

    public static int[][] copierMatrice(int[][] source) {
        int[][] copie = new int[source.length][source[0].length];
        for (int i = 0; i < source.length; i++) {
            System.arraycopy(source[i], 0, copie[i], 0, source[i].length);
        }
        return copie;
    }
}
