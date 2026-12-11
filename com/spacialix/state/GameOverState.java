package com.spacialix.state;

import com.spacialix.model.SpaceBoard;

public class GameOverState extends AbstractState {

    public GameOverState(SpaceBoard context) {
        super(context);
    }

    @Override
    public void advance() {
        // In Game Over, the game is frozen: no progression occurs
    }

    @Override
    public void restart() {
        this.context.clearAll();
        this.context.setCurrentState(new InProgressState(this.context));
    }

    @Override
    public boolean isFinished() {
        return true;
    }
}
