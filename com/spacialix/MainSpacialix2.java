package com.spacialix;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.spacialix.factory.TiledMapException;
import com.spacialix.factory.TiledMapFactory;
import com.spacialix.model.GrilleTetris;
import com.spacialix.model.ZoneInterface;
import com.spacialix.render.GrilleRenderer;

/**
 * Point d'entree LibGDX du jeu Spacialix.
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

    private GrilleTetris grilleTetris;
    private GrilleRenderer grilleRenderer;
    private int score;

    @Override
    public void create() {
        this.batch = new SpriteBatch();
        this.moteurFormes = new ShapeRenderer();
        this.policeScore = new BitmapFont();
        this.policeScore.getData().setScale(1.6f);
        this.grilleRenderer = new GrilleRenderer();

        if (Gdx.files.internal("fond_espace.jpg").exists()) {
            this.textureFond = new Texture(Gdx.files.internal("fond_espace.jpg"));
            this.textureFond.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        }

        try {
            TiledMapFactory fabrique = new TiledMapFactory("map_tetris.tmx");
            this.matriceCarte = fabrique.build();
            this.zonePlateau = fabrique.lireZone("plateau");
            this.zoneSuivante = fabrique.lireZone("suivante");
            this.zoneScore = fabrique.lireZone("score");
            this.grilleTetris = GrilleTetris.depuisZone(this.zonePlateau, fabrique.getTailleTuile());
        } catch (TiledMapException e) {
            System.err.println("Erreur chargement TMX : " + e.getMessage());
            this.grilleTetris = new GrilleTetris(18, 20);
        }
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0.04f, 0.04f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (this.textureFond != null) {
            this.batch.begin();
            this.batch.draw(this.textureFond, 0, 0, 0, 0,
                    Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            this.batch.end();
        }

        if (this.zonePlateau == null || this.grilleTetris == null) {
            return;
        }

        this.grilleRenderer.dessinerGrille(this.moteurFormes, this.zonePlateau, this.grilleTetris);

        this.grilleRenderer.dessinerCadreZone(this.moteurFormes, this.zonePlateau, Color.CYAN);
        this.grilleRenderer.dessinerCadreZone(this.moteurFormes, this.zoneSuivante, Color.GOLD);
        this.grilleRenderer.dessinerCadreZone(this.moteurFormes, this.zoneScore, Color.LIME);

        this.batch.begin();
        if (this.zoneSuivante != null) {
            this.policeScore.setColor(Color.GOLD);
            this.policeScore.draw(this.batch, "SUIVANTE",
                    this.zoneSuivante.getX() + 18,
                    this.zoneSuivante.getY() + this.zoneSuivante.getHauteur() + 28);
        }
        if (this.zoneScore != null) {
            this.policeScore.setColor(Color.LIME);
            this.policeScore.draw(this.batch, "SCORE : " + this.score,
                    this.zoneScore.getX() + 15,
                    this.zoneScore.getY() + this.zoneScore.getHauteur() / 2f + 8);
        }
        this.batch.end();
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
