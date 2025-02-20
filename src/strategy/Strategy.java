package strategy;


import ast.createStrategy.CreateStrategy;
import libs.Action;
import libs.GameState;
import player.Player;

import java.util.HashMap;

public class Strategy implements IStrategy {
    CreateStrategy ast;

    public Strategy(CreateStrategy ast) {
        this.ast = ast;
    }

    @Override
    public Action decideAction(GameState gm, Player player) {
        return null;
    }
}