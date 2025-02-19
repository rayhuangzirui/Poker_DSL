package mock;

import libs.Action;
import libs.Fold;
import libs.GameState;
import strategy.IStrategy;

import java.util.HashMap;

public class StrategyMock implements IStrategy {

    @Override
    public Action decideAction(GameState gm, HashMap<String, Integer> playerAttributes) {
        return new Fold();
    }
}
