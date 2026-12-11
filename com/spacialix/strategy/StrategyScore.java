package com.spacialix.strategy;

import com.spacialix.model.SpaceBoard;

public class StrategyScore extends AbstractStrategy {

    private final int pointsPerColumn;

    public StrategyScore(SpaceBoard context) {
        this(context, 100);
    }

    public StrategyScore(SpaceBoard context, int pointsPerColumn) {
        super(context);
        this.pointsPerColumn = pointsPerColumn;
    }

    @Override
    public int computePoints(int clearedColumns) {
        if (clearedColumns <= 0) {
            return 0;
        }
        return clearedColumns * this.pointsPerColumn;
    }
}
