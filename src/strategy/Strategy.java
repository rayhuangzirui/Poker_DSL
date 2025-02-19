package strategy;

import ast.PlayerStrategy;
import libs.Action;
import libs.GameState;

import java.util.HashMap;

public class Strategy implements IStrategy {
    PlayerStrategy playerStrategy;

    public Strategy(PlayerStrategy playerStrategy) {
        this.playerStrategy = playerStrategy;
    }

    @Override
    public Action decideAction(GameState gm, HashMap<String, Object> playerAttributes) {
        // TODO
        return null;
    }
}
