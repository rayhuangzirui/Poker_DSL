package mock;

import libs.Action;
import libs.Fold;
import libs.GameState;
import player.Player;
import strategy.IStrategy;

import java.util.HashMap;
import java.util.List;

public class StrategyMock implements IStrategy {

    @Override
    public Action decideAction(GameState gm, Player player, List<IStrategy> referencedStrategies) {

        return new Fold();
    }
}
