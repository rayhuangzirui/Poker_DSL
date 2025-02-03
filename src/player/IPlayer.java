package player;

import libs.Action;
import libs.GameState;

public interface IPlayer {
    Action decideAction(GameState gameState);
}
