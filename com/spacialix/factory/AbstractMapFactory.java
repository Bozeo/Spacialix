package com.spacialix.factory;

import com.spacialix.model.ZoneInterface;

/**
 * Fabrique abstraite definissant le contrat de chargement d'une carte ou d'une piece
 * ainsi que des zones d'interface associees.
 */
public abstract class AbstractMapFactory {

    /** Chemin vers le fichier source de la carte ou de la piece. */
    protected String cheminFichier;

    /** Grille 2D contenant les identifiants de tuiles lus. */
    protected int[][] matrice;

    /**
     * Initialise la fabrique avec le chemin du fichier source.
     *
     * @param cheminFichier chemin relatif ou absolu vers le fichier a charger
     */
    public AbstractMapFactory(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    /**
     * Retourne le chemin du fichier source associe a cette fabrique.
     *
     * @return chemin du fichier
     */
    public String getCheminFichier() {
        return this.cheminFichier;
    }

    /**
     * Construit et retourne la grille 2D d'entiers correspondant aux tuiles lues.
     *
     * @return un tableau 2D d'entiers correspondant aux tuiles de Tiled
     * @throws TiledMapException si le fichier source est invalide ou illisible
     */
    public abstract int[][] build() throws TiledMapException;

    /**
     * Extrait une zone rectangulaire nommee (plateau, suivante, score) depuis la carte.
     *
     * @param nomZone nom de la zone definie dans l'editeur
     * @return la ZoneInterface correspondante
     * @throws TiledMapException si la zone est introuvable ou le fichier illisible
     */
    public abstract ZoneInterface lireZone(String nomZone) throws TiledMapException;
}
