package com.spacialix.model;

public class Piece {

    private int[][] shape;
    private int col;
    private int row;

    public Piece(int[][] shape, int startCol, int startRow) {
        if (shape == null || shape.length == 0 || shape[0].length == 0) {
            throw new IllegalArgumentException("La forme d'une pièce ne peut pas être vide.");
        }
        this.shape = copyMatrix(shape);
        this.col = startCol;
        this.row = startRow;
    }

    public int[][] getShape() {
        return copyMatrix(this.shape);
    }

    public int getCol() {
        return this.col;
    }

    public int getRow() {
        return this.row;
    }

    public void setPosition(int col, int row) {
        this.col = col;
        this.row = row;
    }

    /**
     * Moves the piece by the given column and row offsets.
     *
     * @param deltaCol horizontal offset
     * @param deltaRow vertical offset
     */
    public void move(int deltaCol, int deltaRow) {
        this.col += deltaCol;
        this.row += deltaRow;
    }

    public int[][] getRotatedShape() {
        int rows = this.shape.length;
        int cols = this.shape[0].length;
        int[][] rotated = new int[cols][rows];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                rotated[c][rows - 1 - r] = this.shape[r][c];
            }
        }
        return rotated;
    }

    public void rotate() {
        this.shape = getRotatedShape();
    }

    /**
     * Creates a deep copy of a 2D integer matrix to protect encapsulation
     *
     * @param source matrix to copy
     * @return copied 2D array
     */
    private int[][] copyMatrix(int[][] source) {
        int[][] copy = new int[source.length][source[0].length];
        for (int i = 0; i < source.length; i++) {
            System.arraycopy(source[i], 0, copy[i], 0, source[i].length);
        }
        return copy;
    }
}
