package com.spacialix.model;

/**
 * Represente une zone rectangulaire definie dans Tiled (plateau, suivante, score).
 */
public class ZoneInterface {

    private final float x;
    private final float y;
    private final float largeur;
    private final float hauteur;

    /**
     * Construit une zone rectangulaire aux coordonnees LibGDX (origine en bas a gauche).
     *
     * @param x       abscisse en pixels
     * @param y       ordonnee en pixels (repere LibGDX)
     * @param largeur largeur en pixels
     * @param hauteur hauteur en pixels
     */
    public ZoneInterface(float x, float y, float largeur, float hauteur) {
        this.x = x;
        this.y = y;
        this.largeur = largeur;
        this.hauteur = hauteur;
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public float getLargeur() {
        return this.largeur;
    }

    public float getHauteur() {
        return this.hauteur;
    }
}
