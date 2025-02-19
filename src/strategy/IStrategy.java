package strategy;

import libs.Action;
import libs.GameState;

import java.util.HashMap;

public interface IStrategy {
    Action decideAction(GameState gm, HashMap<String, Integer> playerAttributes);
}
