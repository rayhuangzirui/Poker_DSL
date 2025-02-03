package playerstrategy;

import libs.Action;
import libs.GameState;

public interface IPlayerStrategy {
    Action decideAction(GameState gameState);
}
