package com.spacialix.state;

import com.spacialix.model.SpaceBoard;

public abstract class AbstractState {

    protected SpaceBoard context;
    
    public AbstractState(SpaceBoard context) {
        this.context = context;
    }

    public abstract void advance();

    public abstract void restart();

    public abstract boolean isFinished();
}
