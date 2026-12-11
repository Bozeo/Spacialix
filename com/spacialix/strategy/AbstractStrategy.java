package com.spacialix.strategy;

import com.spacialix.model.SpaceBoard;

public abstract class AbstractStrategy {

    protected SpaceBoard context;

    public AbstractStrategy(SpaceBoard context) {
        this.context = context;
    }

    /**
     * Computes the points earned for a given number of cleared columns.
     *
     * @param clearedColumns number of simultaneously cleared columns
     * @return number of points to award
     */
    public abstract int computePoints(int clearedColumns);
}
