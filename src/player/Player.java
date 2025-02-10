package player;

import libs.Action;
import libs.GameState;
import libs.exceptions.NoStrategyException;
import strategy.IStrategy;

public class Player implements IPlayer {
    IStrategy strategy = null;

    @Override
    public void assignStrategy(IStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public Action decideAction(GameState gameState) throws NoStrategyException {
        if (strategy == null) {
            throw new NoStrategyException("Strategy not assigned before being called");
        }

        return strategy.decideAction(gameState);

    }
}
