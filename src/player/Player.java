package player;

import libs.Action;
import libs.GameState;
import strategy.IStrategy;

public class Player implements IPlayer {
    IStrategy strategy = null;

    @Override
    public void assignStrategy(IStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public Action decideAction(GameState gameState) {
        return null;
    }
}
