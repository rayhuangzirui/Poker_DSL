package strategy;

import libs.Action;
import libs.GameState;
import player.Player;

import java.util.HashMap;

public interface IStrategy {

    Action decideAction(GameState gm, Player player);

}
