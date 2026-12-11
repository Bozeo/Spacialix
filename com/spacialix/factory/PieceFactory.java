package com.spacialix.factory;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.spacialix.model.Piece;
import com.spacialix.model.SpaceBoard;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PieceFactory {

    private final List<int[][]> loadedShapes;
    private final Random random;

    public PieceFactory() {
        this("pieces.tmx");
    }

    public PieceFactory(String filePath) {
        this.loadedShapes = new ArrayList<int[][]>();
        this.random = new Random();
        loadPieces(filePath);
    }

    private void loadPieces(String filePath) {
        if (Gdx.files == null) {
            throw new IllegalStateException("LibGDX non initialisé : impossible de lire " + filePath);
        }
        FileHandle handle = Gdx.files.internal(filePath);
        if (!handle.exists()) {
            throw new IllegalStateException("Fichier introuvable dans assets : " + filePath);
        }

        List<int[]> currentBlock = new ArrayList<int[]>();
        boolean inCsvData = false;

        try (BufferedReader reader = new BufferedReader(handle.reader("UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String cleanLine = line.trim();

                if (cleanLine.startsWith("<layer ")) {
                    addIfValid(currentBlock);
                    currentBlock.clear();
                } else if (cleanLine.startsWith("<data")) {
                    inCsvData = true;
                } else if (cleanLine.startsWith("</data>")) {
                    inCsvData = false;
                } else if (cleanLine.startsWith("</layer>") || cleanLine.equals("---") || cleanLine.isEmpty()) {
                    if (!inCsvData || cleanLine.startsWith("</layer>")) {
                        addIfValid(currentBlock);
                        currentBlock.clear();
                    }
                } else if (cleanLine.contains(",") || cleanLine.matches("[0-9\\s]+")) {
                    currentBlock.add(parseLine(cleanLine));
                }
            }
            addIfValid(currentBlock);
        } catch (IOException | NumberFormatException e) {
            throw new IllegalStateException("Erreur de lecture de " + filePath + " : " + e.getMessage(), e);
        }

        if (this.loadedShapes.isEmpty()) {
            throw new IllegalStateException("Aucune pièce trouvée dans " + filePath);
        }
    }

    public Piece pickRandomPiece(SpaceBoard board) {
        if (board == null) {
            throw new IllegalArgumentException("Le plateau ne peut pas être nul.");
        }
        if (this.loadedShapes.isEmpty()) {
            throw new IllegalStateException("Aucun calque de pièce disponible.");
        }

        int layerIndex = this.random.nextInt(this.loadedShapes.size());
        int[][] layerShape = this.loadedShapes.get(layerIndex);

        int startCol = 0;
        int startRow = Math.max(0, (board.getRowCount() - layerShape.length) / 2);

        return new Piece(layerShape, startCol, startRow);
    }

    public int getPieceCount() {
        return this.loadedShapes.size();
    }

    private void addIfValid(List<int[]> rows) {
        int[][] trimmed = trimEmptyBorders(rows);
        if (trimmed != null) {
            this.loadedShapes.add(trimmed);
        }
    }

    /**
     * Converts a CSV or space-separated line of tile IDs into an integer array.
     *
     * @param text raw text line from the TMX data block
     * @return array of integer tile IDs
     */
    private int[] parseLine(String text) {
        String cleaned = text.endsWith(",") ? text.substring(0, text.length() - 1) : text;
        String[] elements = cleaned.contains(",") ? cleaned.split(",") : cleaned.trim().split("\\s+");
        int[] values = new int[elements.length];
        for (int i = 0; i < elements.length; i++) {
            values[i] = Integer.parseInt(elements[i].trim());
        }
        return values;
    }
    
    /**
     * Removes empty rows and columns around a piece so only its actual blocks remain
     * 
     * @param rows raw 2D layer rows (e.g. 5x5 grid with empty margins)
     * @return cropped 2D matrix, or null if the layer is completely empty
     */
    private int[][] trimEmptyBorders(List<int[]> rows) {
        if (rows.isEmpty()) {
            return null;
        }
        int rowCount = rows.size();
        int colCount = rows.get(0).length;
        int minR = rowCount, maxR = -1, minC = colCount, maxC = -1;

        for (int r = 0; r < rowCount; r++) {
            int[] row = rows.get(r);
            for (int c = 0; c < row.length; c++) {
                if (row[c] != 0) {
                    if (r < minR) minR = r;
                    if (r > maxR) maxR = r;
                    if (c < minC) minC = c;
                    if (c > maxC) maxC = c;
                }
            }
        }
        if (maxR < minR || maxC < minC) {
            return null;
        }

        int height = maxR - minR + 1;
        int width = maxC - minC + 1;
        int[][] result = new int[height][width];
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                result[r][c] = rows.get(minR + r)[minC + c];
            }
        }
        return result;
    }
}
