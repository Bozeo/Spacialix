package com.spacialix;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.spacialix.factory.PieceFactory;
import com.spacialix.factory.TiledMapException;
import com.spacialix.factory.TiledMapFactory;
import com.spacialix.model.Piece;
import com.spacialix.model.PlateauSpatial;
import com.spacialix.model.ZoneInterface;
import com.spacialix.render.GrilleRenderer;
import com.spacialix.view.VueSpacialix;

public class MainSpacialix extends ApplicationAdapter {

    private SpriteBatch batch;
    private ShapeRenderer moteurFormes;
    private Texture textureFond;
    private BitmapFont policeScore;

    private int[][] matriceCarte;
    private ZoneInterface zonePlateau;
    private ZoneInterface zoneSuivante;
    private ZoneInterface zoneScore;

    private GrilleRenderer grilleRenderer;
    private PlateauSpatial plateau;
    private VueSpacialix vue;
    
    private PieceFactory pieceFactory;
    private Piece pieceAleatoire;
	private TiledMap cartePieces;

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
            this.plateau = new PlateauSpatial(this.zonePlateau, fabrique.getTailleTuile());
        } catch (TiledMapException e) {
            System.err.println("Erreur chargement TMX : " + e.getMessage());
            this.plateau = new PlateauSpatial(18, 20);
        }

        // 2. Creation de la Vue
        this.vue = new VueSpacialix(this.plateau);

        // 3. Abonnement de la Vue au Modele (patron Observer)
        this.plateau.add(this.vue);
        
        this.cartePieces = new TmxMapLoader().load("pieces.tmx");
        this.pieceFactory = new PieceFactory();
        this.pieceAleatoire = this.pieceFactory.choisirPieceParmiCalques(this.plateau);
       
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

        if (this.zonePlateau == null || this.plateau == null) {
            return;
        }

        this.grilleRenderer.dessinerGrille(this.moteurFormes, this.zonePlateau, this.plateau);
        this.grilleRenderer.dessinerCadreZone(this.moteurFormes, this.zonePlateau, Color.CYAN);
        this.grilleRenderer.dessinerCadreZone(this.moteurFormes, this.zoneSuivante, Color.GOLD);
        this.grilleRenderer.dessinerCadreZone(this.moteurFormes, this.zoneScore, Color.LIME);

        this.batch.begin();
        this.grilleRenderer.dessinerPieceDansZone(this.batch, this.cartePieces, this.zoneSuivante, this.pieceAleatoire);

        if (this.zoneSuivante != null) {
            this.policeScore.setColor(Color.GOLD);
            this.policeScore.draw(this.batch, "SUIVANTE",
                    this.zoneSuivante.getX() + 18,
                    this.zoneSuivante.getY() + this.zoneSuivante.getHauteur() + 28);
        }
        if (this.zoneScore != null) {
            this.policeScore.setColor(Color.LIME);
            this.policeScore.draw(this.batch, "SCORE : " + this.vue.getScoreAffiche(),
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
        if (this.cartePieces != null) {
        	this.cartePieces.dispose();
        }
    }
}
