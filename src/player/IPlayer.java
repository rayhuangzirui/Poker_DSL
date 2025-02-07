package player;

import libs.Action;
import libs.GameState;
import strategy.IStrategy;

public interface IPlayer {
    void assignStrategy(IStrategy strategy);
    Action decideAction(GameState gameState);
}
