package com.spacialix;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.spacialix.factory.AbstractMapFactory;
import com.spacialix.factory.TiledMapException;
import com.spacialix.factory.TiledMapFactory;
import com.spacialix.model.ZoneInterface;

/**
 * Point d'entree LibGDX du jeu Spacialix affichant la carte Tiled et ses zones.
 */
public class MainSpacialix extends ApplicationAdapter {

    private SpriteBatch batch;
    private ShapeRenderer moteurFormes;
    private Texture textureFond;
    private BitmapFont policeScore;

    private int[][] matriceCarte;
    private ZoneInterface zonePlateau;
    private ZoneInterface zoneSuivante;
    private ZoneInterface zoneScore;

    @Override
    public void create() {
        this.batch = new SpriteBatch();
        this.moteurFormes = new ShapeRenderer();
        this.policeScore = new BitmapFont();
        this.policeScore.getData().setScale(1.6f);

        // Chargement du fond spatial (fond.png doit etre dans le dossier assets/)
        if (Gdx.files.internal("fond_espace.jpg").exists()) {
            this.textureFond = new Texture(Gdx.files.internal("fond_espace.jpg"));
            this.textureFond.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        }

        // Lecture de map_tetris.tmx via notre Factory
        try {
            AbstractMapFactory fabrique = new TiledMapFactory("map_tetris.tmx");
            this.matriceCarte = fabrique.build();
            this.zonePlateau = fabrique.lireZone("plateau");
            this.zoneSuivante = fabrique.lireZone("suivante");
            this.zoneScore = fabrique.lireZone("score");
        } catch (TiledMapException e) {
            System.err.println("Erreur chargement TMX : " + e.getMessage());
        }
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0.04f, 0.04f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 1. Dessin du fond spatial en mosaique
        if (this.textureFond != null) {
            this.batch.begin();
            this.batch.draw(this.textureFond, 0, 0, 0, 0,
                    Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            this.batch.end();
        }

        if (this.zonePlateau == null) {
            return;
        }

        // 2. Dessin de la grille du plateau (18x18 cases de 32px)
        dessinerGrillePlateau();

        // 3. Dessin des cadres des 3 zones (plateau, suivante, score)
        this.moteurFormes.begin(ShapeRenderer.ShapeType.Line);
        this.moteurFormes.setColor(Color.CYAN);
        dessinerCadre(this.zonePlateau);
        this.moteurFormes.setColor(Color.GOLD);
        dessinerCadre(this.zoneSuivante);
        this.moteurFormes.setColor(Color.LIME);
        dessinerCadre(this.zoneScore);
        this.moteurFormes.end();

        // 4. Affichage des textes dans les zones suivante et score
        this.batch.begin();
        this.policeScore.setColor(Color.GOLD);
        this.policeScore.draw(this.batch, "SUIVANTE",
                this.zoneSuivante.getX() + 18,
                this.zoneSuivante.getY() + this.zoneSuivante.getHauteur() + 28);

        this.policeScore.setColor(Color.LIME);
        this.policeScore.draw(this.batch, "SCORE : 0",
                this.zoneScore.getX() + 15,
                this.zoneScore.getY() + this.zoneScore.getHauteur() / 2f + 8);
        this.batch.end();
    }

    private void dessinerGrillePlateau() {
        int nbLignes = 18;
        int nbColonnes = 18;
        float tailleCase = this.zonePlateau.getLargeur() / nbColonnes;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        this.moteurFormes.begin(ShapeRenderer.ShapeType.Line);
        this.moteurFormes.setColor(new Color(0.3f, 0.7f, 1f, 0.25f));
        for (int l = 0; l < nbLignes; l++) {
            for (int c = 0; c < nbColonnes; c++) {
                float x = this.zonePlateau.getX() + c * tailleCase;
                float y = this.zonePlateau.getY() + l * tailleCase;
                this.moteurFormes.rect(x, y, tailleCase, tailleCase);
            }
        }
        this.moteurFormes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void dessinerCadre(ZoneInterface zone) {
        this.moteurFormes.rect(zone.getX(), zone.getY(), zone.getLargeur(), zone.getHauteur());
    }

    @Override
    public void dispose() {
        this.batch.dispose();
        this.moteurFormes.dispose();
        this.policeScore.dispose();
        if (this.textureFond != null) {
            this.textureFond.dispose();
        }
    }
}
