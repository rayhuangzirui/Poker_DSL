package mock;

import libs.Action;
import libs.Fold;
import libs.GameState;
import strategy.IStrategy;

public class StrategyMock implements IStrategy {

    @Override
    public Action decideAction(GameState gm) {
        return new Fold();
    }
}
