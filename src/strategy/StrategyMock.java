package strategy;

import libs.Action;
import libs.Fold;
import libs.GameState;

public class StrategyMock implements IStrategy{

    @Override
    public Action decideAction(GameState gm) {
        return new Fold();
    }
}
