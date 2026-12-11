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
import com.spacialix.controller.ControllerKeyBoard;
import com.spacialix.factory.PieceFactory;
import com.spacialix.factory.TiledMapException;
import com.spacialix.factory.TiledMapFactory;
import com.spacialix.model.SpaceBoard;
import com.spacialix.model.ZoneInterface;
import com.spacialix.render.GridRenderer;
import com.spacialix.view.ViewSpacialix;

public class MainSpacialix extends ApplicationAdapter {

    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture backgroundTexture;
    private BitmapFont scoreFont;

    private ZoneInterface boardZone;
    private ZoneInterface nextZone;
    private ZoneInterface scoreZone;

    private GridRenderer gridRenderer;
    private SpaceBoard board;
    private ViewSpacialix view;

    private PieceFactory pieceFactory;
    private TiledMap piecesMap;

    @Override
    public void create() {
        this.batch = new SpriteBatch();
        this.shapeRenderer = new ShapeRenderer();
        this.scoreFont = new BitmapFont();
        this.scoreFont.getData().setScale(1.6f);
        this.gridRenderer = new GridRenderer();

        if (Gdx.files.internal("fond_espace.jpg").exists()) {
            this.backgroundTexture = new Texture(Gdx.files.internal("fond_espace.jpg"));
            this.backgroundTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            this.backgroundTexture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        }

        try {
            TiledMapFactory factory = new TiledMapFactory("map_spacialix.tmx");
            this.boardZone = factory.readZone("plateau");
            this.nextZone = factory.readZone("suivante");
            this.scoreZone = factory.readZone("score");
            this.board = new SpaceBoard(this.boardZone, factory.getTileSize());
        } catch (TiledMapException e) {
            System.err.println("Erreur chargement TMX: " + e.getMessage());
            this.board = new SpaceBoard(18, 20);
        }

        this.view = new ViewSpacialix(this.board);

        this.piecesMap = new TmxMapLoader().load("pieces.tmx");
        this.pieceFactory = new PieceFactory();
        this.board.initPieces(this.pieceFactory);

        ControllerKeyBoard controller = new ControllerKeyBoard(this.board, this.pieceFactory);
        Gdx.input.setInputProcessor(controller.createKeyListener());
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0.04f, 0.04f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (this.boardZone == null || this.board == null) {
            return;
        }

        // Update game logic (falling from left to right)
        this.board.updateRightFall(Gdx.graphics.getDeltaTime(), this.pieceFactory);

        // Draw textures (tiled background, locked blocks, current piece, next piece)
        this.batch.begin();
        if (this.backgroundTexture != null) {
            this.batch.draw(
                    this.backgroundTexture,
                    0, 0,
                    0, 0,
                    Gdx.graphics.getWidth(), Gdx.graphics.getHeight()
            );
        }
        this.gridRenderer.drawLockedBlocks(
                this.batch, this.piecesMap, this.boardZone, this.board);
        this.gridRenderer.drawPieceOnGrid(
                this.batch, this.piecesMap, this.boardZone, this.board, this.board.getCurrentPiece());
        this.gridRenderer.drawPieceInZone(
                this.batch, this.piecesMap, this.nextZone, this.board.getNextPiece());
        this.batch.end();

        // Draw grid lines and zone borders on top of tiles
        this.gridRenderer.drawGrid(this.shapeRenderer, this.boardZone, this.board);
        this.gridRenderer.drawZoneBorder(this.shapeRenderer, this.boardZone, Color.CYAN);
        this.gridRenderer.drawZoneBorder(this.shapeRenderer, this.nextZone, Color.GOLD);
        this.gridRenderer.drawZoneBorder(this.shapeRenderer, this.scoreZone, Color.LIME);

        // Draw User Interface text (NEXT, SCORE, and GAME OVER)
        this.batch.begin();
        if (this.nextZone != null) {
            this.scoreFont.setColor(Color.GOLD);
            this.scoreFont.draw(this.batch, "NEXT",
                    this.nextZone.getX() + 18,
                    this.nextZone.getY() + this.nextZone.getHeight() + 28);
        }
        if (this.scoreZone != null) {
            this.scoreFont.setColor(Color.LIME);
            this.scoreFont.draw(this.batch, "SCORE: " + this.view.getDisplayedScore(),
                    this.scoreZone.getX() + 15,
                    this.scoreZone.getY() + this.scoreZone.getHeight() / 2f + 8);
        }
        if (this.view.isGameOverDisplayed()) {
            this.scoreFont.setColor(Color.SALMON);
            this.scoreFont.draw(this.batch, "GAME OVER - Press R to restart",
                    this.boardZone.getX() + 40,
                    this.boardZone.getY() + this.boardZone.getHeight() / 2f);
        }
        this.batch.end();
    }

    @Override
    public void dispose() {
        this.batch.dispose();
        this.shapeRenderer.dispose();
        this.scoreFont.dispose();
        if (this.backgroundTexture != null) {
            this.backgroundTexture.dispose();
        }
        if (this.piecesMap != null) {
            this.piecesMap.dispose();
        }
    }
}
