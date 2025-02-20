package strategy;

import libs.Action;
import libs.GameState;
import player.Player;

import java.util.HashMap;
import java.util.List;

public interface IStrategy {

    Action decideAction(GameState gm, Player player, List<IStrategy> referencedStrategies);

}
