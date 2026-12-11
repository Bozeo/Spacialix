package com.spacialix.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.spacialix.model.Piece;
import com.spacialix.model.SpaceBoard;
import com.spacialix.model.ZoneInterface;

public class GridRenderer {

    private final Color gridColor;
    private final Color rightBorderColor;

    public GridRenderer() {
        this(
                new Color(0.35f, 0.75f, 1f, 0.25f),
                new Color(1f, 0.45f, 0.2f, 0.85f)
        );
    }

    public GridRenderer(Color gridColor, Color rightBorderColor) {
        this.gridColor = gridColor;
        this.rightBorderColor = rightBorderColor;
    }

    /**
     * Computes the square cell size that fits inside the board zone.
     *
     * @param boardZone rectangular board zone
     * @param board     game board model
     * @return cell size in pixels
     */
    public float computeCellSize(ZoneInterface boardZone, SpaceBoard board) {
        float byWidth = boardZone.getWidth() / board.getColCount();
        float byHeight = boardZone.getHeight() / board.getRowCount();
        return Math.min(byWidth, byHeight);
    }

    public void drawGrid(ShapeRenderer shapeRenderer, ZoneInterface boardZone, SpaceBoard board) {
        if (boardZone == null || board == null) {
            return;
        }

        float cellSize = computeCellSize(boardZone, board);
        float originX = boardZone.getX();
        float originY = boardZone.getY();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(this.gridColor);

        for (int col = 0; col < board.getColCount(); col++) {
            for (int row = 0; row < board.getRowCount(); row++) {
                float x = originX + col * cellSize;
                float y = originY + row * cellSize;
                shapeRenderer.rect(x, y, cellSize, cellSize);
            }
        }

        shapeRenderer.setColor(this.rightBorderColor);
        float rightEdgeX = originX + board.getColCount() * cellSize;
        float topEdgeY = originY + board.getRowCount() * cellSize;
        shapeRenderer.line(rightEdgeX, originY, rightEdgeX, topEdgeY);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void drawZoneBorder(ShapeRenderer shapeRenderer, ZoneInterface zone, Color color) {
        if (zone == null) {
            return;
        }
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(color);
        shapeRenderer.rect(zone.getX(), zone.getY(), zone.getWidth(), zone.getHeight());
        shapeRenderer.end();
    }

    public void drawPieceInZone(SpriteBatch batch, TiledMap tilesetMap,
                                ZoneInterface nextZone, Piece piece) {
        if (batch == null || tilesetMap == null || nextZone == null || piece == null) {
            return;
        }

        float blockSize = 32f;
        int[][] shape = piece.getShape();
        int shapeHeight = shape.length;
        int shapeWidth = shape[0].length;

        float originX = nextZone.getX() + (nextZone.getWidth() - shapeWidth * blockSize) / 2f;
        float originY = nextZone.getY() + (nextZone.getHeight() - shapeHeight * blockSize) / 2f;

        drawShapeMatrix(batch, tilesetMap, shape, originX, originY, blockSize);
    }

    public void drawPieceOnGrid(SpriteBatch batch, TiledMap tilesetMap,
                                ZoneInterface boardZone, SpaceBoard board, Piece piece) {
        if (batch == null || tilesetMap == null || boardZone == null || board == null || piece == null) {
            return;
        }

        float cellSize = computeCellSize(boardZone, board);
        int[][] shape = piece.getShape();

        float originX = boardZone.getX() + piece.getCol() * cellSize;
        float originY = boardZone.getY() + piece.getRow() * cellSize;

        drawShapeMatrix(batch, tilesetMap, shape, originX, originY, cellSize);
    }

    public void drawLockedBlocks(SpriteBatch batch, TiledMap piecesMap,
                                 ZoneInterface boardZone, SpaceBoard board) {
        if (batch == null || piecesMap == null || boardZone == null || board == null) {
            return;
        }

        float cellSize = computeCellSize(boardZone, board);
        float originX = boardZone.getX();
        float originY = boardZone.getY();

        for (int col = 0; col < board.getColCount(); col++) {
            for (int row = 0; row < board.getRowCount(); row++) {
                int gid = board.getCellValue(col, row);
                if (gid > 0) {
                    TiledMapTile tile = piecesMap.getTileSets().getTile(gid);
                    if (tile != null && tile.getTextureRegion() != null) {
                        float x = originX + col * cellSize;
                        float y = originY + row * cellSize;
                        batch.draw(tile.getTextureRegion(), x, y, cellSize, cellSize);
                    }
                }
            }
        }
    }

    /**
     * Draws a piece from its 2D matrix by rendering each non-empty block with its Tiled texture
     * and adjusting its vertical orientation for LibGDX.
     */
    private void drawShapeMatrix(SpriteBatch batch, TiledMap tilesetMap, int[][] shape,
                                 float originX, float originY, float tileSize) {
        int shapeHeight = shape.length;
        for (int r = 0; r < shapeHeight; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                int gid = shape[r][c];
                if (gid > 0) {
                    TiledMapTile tile = tilesetMap.getTileSets().getTile(gid);
                    if (tile != null && tile.getTextureRegion() != null) {
                        batch.draw(tile.getTextureRegion(),
                                originX + c * tileSize,
                                originY + (shapeHeight - 1 - r) * tileSize,
                                tileSize, tileSize);
                    }
                }
            }
        }
    }
}
