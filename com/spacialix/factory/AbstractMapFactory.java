package com.spacialix.factory;

import com.spacialix.model.ZoneInterface;

public abstract class AbstractMapFactory {

    protected String filePath;
    protected int[][] matrix;

    public AbstractMapFactory(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePath() {
        return this.filePath;
    }

    /**
     * Builds and returns the 2D integer grid corresponding to the read tiles.
     *
     * @return a 2D integer array corresponding to Tiled tiles
     * @throws TiledMapException if the source file is invalid or unreadable
     */
    public abstract int[][] build() throws TiledMapException;

    /**
     * Extracts a named rectangular zone (plateau, suivante, score) from the map.
     *
     * @param zoneName name of the zone defined in the editor
     * @return the corresponding ZoneInterface
     * @throws TiledMapException if the zone is not found or the file is unreadable
     */
    public abstract ZoneInterface readZone(String zoneName) throws TiledMapException;
}
