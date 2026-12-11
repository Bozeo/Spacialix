package com.spacialix.state;

import com.spacialix.model.SpaceBoard;

public class InProgressState extends AbstractState {

    public InProgressState(SpaceBoard context) {
        super(context);
    }

    @Override
    public void advance() {
        // Transition to Game Over when the spawn area is blocked
        this.context.setCurrentState(new GameOverState(this.context));
    }

    @Override
    public void restart() {
        // During an active game, clear the board and remain in InProgressState
        this.context.clearAll();
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}
