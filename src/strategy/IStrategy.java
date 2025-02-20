package strategy;

import libs.Action;
import libs.GameState;
import player.Player;

public interface IStrategy {
    Action decideAction(GameState gm, Player player);
}
