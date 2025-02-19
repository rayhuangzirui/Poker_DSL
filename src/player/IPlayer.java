package player;

import libs.Action;
import libs.GameState;
import libs.exceptions.InvalidGameStateException;
import libs.exceptions.NoStrategyException;
import strategy.IStrategy;

public interface IPlayer {
    void assignStrategy(IStrategy strategy);
    void addAttribute(String key, Object value);
    void setName(String name);
    Action decideAction(GameState gameState) throws NoStrategyException;
}
