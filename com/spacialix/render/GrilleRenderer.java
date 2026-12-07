package com.spacialix.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.spacialix.model.Piece;
import com.spacialix.model.PlateauSpatial;
import com.spacialix.model.ZoneInterface;

/**
 * Gere l'affichage graphique du quadrillage du plateau Tetris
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
    public float calculerTailleCase(ZoneInterface zonePlateau, PlateauSpatial plateau) {
        float parLargeur = zonePlateau.getLargeur() / plateau.getNbColonnes();
        float parHauteur = zonePlateau.getHauteur() / plateau.getNbLignes();
        return Math.min(parLargeur, parHauteur);
    }

    /**
     * Dessine uniquement le quadrillage du plateau et la bordure droite.
     */
    public void dessinerGrille(ShapeRenderer shapeRenderer, ZoneInterface zonePlateau, PlateauSpatial plateau) {
        if (zonePlateau == null || plateau == null) {
            return;
        }

        float tailleCase = calculerTailleCase(zonePlateau, plateau);
        float origineX = zonePlateau.getX();
        float origineY = zonePlateau.getY();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(this.couleurQuadrillage);

        for (int col = 0; col < plateau.getNbColonnes(); col++) {
            for (int ligne = 0; ligne < plateau.getNbLignes(); ligne++) {
                float x = origineX + col * tailleCase;
                float y = origineY + ligne * tailleCase;
                shapeRenderer.rect(x, y, tailleCase, tailleCase);
            }
        }

        shapeRenderer.setColor(this.couleurBordureDroite);
        float bordDroitX = origineX + plateau.getNbColonnes() * tailleCase;
        float bordHautY = origineY + plateau.getNbLignes() * tailleCase;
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
    /**
     * Dessine une piece centree dans la zone "SUIVANTE" avec des blocs de 32x32 pixels
     * et les textures exactes du fichier TMX.
     */
    public void dessinerPieceDansZone(SpriteBatch batch, TiledMap carteTileset,
                                      ZoneInterface zoneSuivante, Piece piece) {
        if (batch == null || carteTileset == null || zoneSuivante == null || piece == null) {
            return;
        }

        float tailleBloc = 32f;
        int[][] forme = piece.getForme();
        int hauteurForme = forme.length;
        int largeurForme = forme[0].length;

        // Centrage de la piece dans la zoneSuivante
        float origineX = zoneSuivante.getX() + (zoneSuivante.getLargeur() - largeurForme * tailleBloc) / 2f;
        float origineY = zoneSuivante.getY() + (zoneSuivante.getHauteur() - hauteurForme * tailleBloc) / 2f;

        for (int r = 0; r < hauteurForme; r++) {
            for (int c = 0; c < largeurForme; c++) {
                int gid = forme[r][c];
                if (gid > 0) {
                    TiledMapTile tuile = carteTileset.getTileSets().getTile(gid);
                    if (tuile != null) {
                        batch.draw(tuile.getTextureRegion(),
                                origineX + c * tailleBloc,
                                origineY + (hauteurForme - 1 - r) * tailleBloc,
                                tailleBloc, tailleBloc);
                    }
                }
            }
        }
    }
    
    
}
