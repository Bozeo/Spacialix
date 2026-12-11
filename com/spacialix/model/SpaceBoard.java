package com.spacialix.model;

import com.spacialix.factory.PieceFactory;
import com.spacialix.observer.Observable;
import com.spacialix.state.AbstractState;
import com.spacialix.state.InProgressState;
import com.spacialix.strategy.AbstractStrategy;
import com.spacialix.strategy.StrategyScore;

public class SpaceBoard extends Observable {

    private final int colCount; // Horizontal axis left -> right (fall direction)
    private final int rowCount; // Vertical axis bottom -> top
    private final int[][] cells; // 0 = empty cell, > 0 = block type/color identifier
    private int score;
    protected AbstractState currentState;
    private float rightFallTimer = 0f;
    private final float rightFallDelay = 0.6f;
    private Piece currentPiece;
    private Piece nextPiece;
    private AbstractStrategy scoreStrategy;

    public SpaceBoard(int colCount, int rowCount) {
        super();

        if (colCount <= 0 || rowCount <= 0) {
            throw new IllegalArgumentException("Les dimensions du plateau doivent etre positives.");
        }
        this.colCount = colCount;
        this.rowCount = rowCount;
        this.cells = new int[colCount][rowCount];
        this.score = 0;
        this.currentState = new InProgressState(this);
        this.scoreStrategy = new StrategyScore(this);
    }

    public SpaceBoard(ZoneInterface boardZone, float tileSize) {
        this(
            (boardZone == null || tileSize <= 0f) ? 18 : Math.max(1, Math.round(boardZone.getWidth() / tileSize)),
            (boardZone == null || tileSize <= 0f) ? 18 : Math.max(1, Math.round(boardZone.getHeight() / tileSize))
        );
    }

    public int getColCount() {
        return this.colCount;
    }

    public int getRowCount() {
        return this.rowCount;
    }

    public int getScore() {
        return this.score;
    }

    public void addPoints(int points) {
        if (points > 0) {
            this.score += points;
            this.notifyObservers();
        }
    }

    public void setCurrentState(AbstractState state) {
        if (state != null) {
            this.currentState = state;
            this.notifyObservers();
        }
    }

    public AbstractState getCurrentState() {
        return this.currentState;
    }

    public void initPieces(PieceFactory factory) {
        if (factory != null) {
            this.currentPiece = factory.pickRandomPiece(this);
            this.nextPiece = factory.pickRandomPiece(this);
            this.notifyObservers();
        }
    }

    public Piece getCurrentPiece() {
        return this.currentPiece;
    }

    public Piece getNextPiece() {
        return this.nextPiece;
    }

    public void advanceGame() {
        this.currentState.advance();
    }

    public void restartGame() {
        this.currentState.restart();
    }

    public boolean isGameOver() {
        return this.currentState.isFinished();
    }

    public boolean isInsideGrid(int col, int row) {
        return col >= 0 && col < this.colCount && row >= 0 && row < this.rowCount;
    }

    public boolean isOccupied(int col, int row) {
        return !isInsideGrid(col, row) || this.cells[col][row] != 0;
    }

    public int getCellValue(int col, int row) {
        if (!isInsideGrid(col, row)) {
            return 0;
        }
        return this.cells[col][row];
    }

    public void setCell(int col, int row, int blockType) {
        if (isInsideGrid(col, row)) {
            this.cells[col][row] = blockType;
            this.notifyObservers();
        }
    }

    public void clearAll() {
        for (int c = 0; c < this.colCount; c++) {
            for (int r = 0; r < this.rowCount; r++) {
                this.cells[c][r] = 0;
            }
        }
        this.score = 0;
        this.notifyObservers();
    }

    public boolean isColumnFull(int col) {
        if (col < 0 || col >= this.colCount) {
            return false;
        }
        for (int row = 0; row < this.rowCount; row++) {
            if (this.cells[col][row] == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Clears all full columns and shifts the columns on the left
     * toward the right (fall direction).
     *
     * @return the number of cleared columns (used for scoring)
     */
    public int clearFullColumns() {
        int clearedColumns = 0;

        for (int col = this.colCount - 1; col >= 0; col--) {
            if (isColumnFull(col)) {
                removeColumnAndShift(col);
                clearedColumns++;
                col++;
            }
        }

        if (clearedColumns > 0) {
            this.notifyObservers();
        }
        return clearedColumns;
    }

    private void removeColumnAndShift(int removedCol) {
        for (int c = removedCol; c > 0; c--) {
            for (int r = 0; r < this.rowCount; r++) {
                this.cells[c][r] = this.cells[c - 1][r];
            }
        }
        for (int r = 0; r < this.rowCount; r++) {
            this.cells[0][r] = 0;
        }
    }

    public boolean canPlace(Piece piece, int targetCol, int targetRow) {
        if (piece == null) {
            return false;
        }
        int[][] shape = piece.getShape();
        int height = shape.length;

        for (int r = 0; r < height; r++) {
            int gridRow = targetRow + (height - 1 - r);
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] != 0) {
                    int gridCol = targetCol + c;
                    if (isOccupied(gridCol, gridRow)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public void lockPiece(Piece piece) {
        if (piece == null) {
            return;
        }
        int[][] shape = piece.getShape();
        int height = shape.length;

        for (int r = 0; r < height; r++) {
            int gridRow = piece.getRow() + (height - 1 - r);
            for (int c = 0; c < shape[r].length; c++) {
                int gid = shape[r][c];
                if (gid != 0) {
                    int gridCol = piece.getCol() + c;
                    if (isInsideGrid(gridCol, gridRow)) {
                        this.cells[gridCol][gridRow] = gid;
                    }
                }
            }
        }
        this.notifyObservers();
    }

    public void updateRightFall(float delta, PieceFactory factory) {
        if (this.currentPiece == null || factory == null || isGameOver()) {
            return;
        }

        this.rightFallTimer += delta;
        if (this.rightFallTimer >= this.rightFallDelay) {
            this.rightFallTimer = 0f;
            int nextCol = this.currentPiece.getCol() + 1;

            if (canPlace(this.currentPiece, nextCol, this.currentPiece.getRow())) {
                this.currentPiece.move(1, 0);
            } else {
                lockPiece(this.currentPiece);
                int clearedColumns = clearFullColumns();
                if (clearedColumns > 0) {
                	addPoints(this.scoreStrategy.computePoints(clearedColumns));
                }
                // Next piece becomes the current piece, and a new next piece is drawn
                this.currentPiece = this.nextPiece;
                this.nextPiece = factory.pickRandomPiece(this);

                // If the new piece cannot spawn, switch to Game Over
                if (!canPlace(this.currentPiece, this.currentPiece.getCol(), this.currentPiece.getRow())) {
                    this.currentState.advance();
                }
            }
            this.notifyObservers();
        }
    }

    public void movePieceVertically(int deltaRow) {
        if (this.currentPiece == null || isGameOver()) {
            return;
        }
        int newRow = this.currentPiece.getRow() + deltaRow;
        if (canPlace(this.currentPiece, this.currentPiece.getCol(), newRow)) {
            this.currentPiece.move(0, deltaRow);
            this.notifyObservers();
        }
    }

    public void accelerateRightFall() {
        if (this.currentPiece == null || isGameOver()) {
            return;
        }
        int nextCol = this.currentPiece.getCol() + 1;
        if (canPlace(this.currentPiece, nextCol, this.currentPiece.getRow())) {
            this.currentPiece.move(1, 0);
            this.notifyObservers();
        }
    }

    public void rotateCurrentPiece() {
        if (this.currentPiece == null || isGameOver()) {
            return;
        }
        Piece testCopy = new Piece(
                this.currentPiece.getRotatedShape(),
                this.currentPiece.getCol(),
                this.currentPiece.getRow()
        );
        if (canPlace(testCopy, testCopy.getCol(), testCopy.getRow())) {
            this.currentPiece.rotate();
            this.notifyObservers();
        }
    }
}
