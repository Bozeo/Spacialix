package com.spacialix.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.spacialix.model.GrilleTetris;
import com.spacialix.model.ZoneInterface;

/**
 * Gere l'affichage graphique de la grille Tetris, de son quadrillage
 * et des contours des zones de l'interface.
 */
public class GrilleRenderer {

    private final Color couleurQuadrillage;
    private final Color couleurBordureDroite;

    public GrilleRenderer() {
        this(
                new Color(0.35f, 0.75f, 1f, 0.25f),
                new Color(1f, 0.45f, 0.2f, 0.85f)
        );
    }

    public GrilleRenderer(Color couleurQuadrillage, Color couleurBordureDroite) {
        this.couleurQuadrillage = couleurQuadrillage;
        this.couleurBordureDroite = couleurBordureDroite;
    }

    /**
     * Calcule la taille d'une case carree qui tient dans la zone plateau.
     */
    public float calculerTailleCase(ZoneInterface zonePlateau, GrilleTetris grille) {
        float parLargeur = zonePlateau.getLargeur() / grille.getNbColonnes();
        float parHauteur = zonePlateau.getHauteur() / grille.getNbLignes();
        return Math.min(parLargeur, parHauteur);
    }

    /**
     * Dessine les blocs fixes puis le quadrillage de la grille.
     */
    public void dessinerGrille(ShapeRenderer shapeRenderer, ZoneInterface zonePlateau, GrilleTetris grille) {
        if (zonePlateau == null || grille == null) {
            return;
        }

        float tailleCase = calculerTailleCase(zonePlateau, grille);
        float origineX = zonePlateau.getX();
        float origineY = zonePlateau.getY();

        // 1. Blocs poses
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int col = 0; col < grille.getNbColonnes(); col++) {
            for (int ligne = 0; ligne < grille.getNbLignes(); ligne++) {
                Color couleur = grille.getCouleurCase(col, ligne);
                if (couleur != null) {
                    float x = origineX + col * tailleCase;
                    float y = origineY + ligne * tailleCase;
                    shapeRenderer.setColor(couleur);
                    shapeRenderer.rect(x + 1f, y + 1f, tailleCase - 2f, tailleCase - 2f);
                }
            }
        }
        shapeRenderer.end();

        // 2. Quadrillage et bord droit (direction de chute gauche -> droite)
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(this.couleurQuadrillage);

        for (int col = 0; col < grille.getNbColonnes(); col++) {
            for (int ligne = 0; ligne < grille.getNbLignes(); ligne++) {
                float x = origineX + col * tailleCase;
                float y = origineY + ligne * tailleCase;
                shapeRenderer.rect(x, y, tailleCase, tailleCase);
            }
        }

        shapeRenderer.setColor(this.couleurBordureDroite);
        float bordDroitX = origineX + grille.getNbColonnes() * tailleCase;
        float bordHautY = origineY + grille.getNbLignes() * tailleCase;
        shapeRenderer.line(bordDroitX, origineY, bordDroitX, bordHautY);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /**
     * Dessine le contour d'une zone d'interface.
     */
    public void dessinerCadreZone(ShapeRenderer shapeRenderer, ZoneInterface zone, Color couleur) {
        if (zone == null) {
            return;
        }
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(couleur);
        shapeRenderer.rect(zone.getX(), zone.getY(), zone.getLargeur(), zone.getHauteur());
        shapeRenderer.end();
    }
}
