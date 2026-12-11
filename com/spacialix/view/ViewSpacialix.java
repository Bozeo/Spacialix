package com.spacialix.view;

import com.spacialix.model.SpaceBoard;
import com.spacialix.observer.Observer;

public class ViewSpacialix implements Observer {

    private SpaceBoard board;
    private int displayedScore;
    private boolean gameOverDisplayed;

    public ViewSpacialix(SpaceBoard board) {
        this.board = board;
        this.displayedScore = board.getScore();
        this.gameOverDisplayed = board.isGameOver();
        this.board.add(this);
    }

    @Override
    public void update() {
        this.displayedScore = this.board.getScore();
        this.gameOverDisplayed = this.board.isGameOver();
    }

    public int getDisplayedScore() {
        return this.displayedScore;
    }

    public boolean isGameOverDisplayed() {
        return this.gameOverDisplayed;
    }
}
