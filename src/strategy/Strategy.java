package strategy;



import ast.createStrategy.CreateStrategy;

import libs.Action;
import libs.GameState;
import player.Player;
import visitor.StrategyVisitor;


public class Strategy implements IStrategy {
    CreateStrategy ast;

    public Strategy(CreateStrategy ast) {
        this.ast = ast;
    }

    @Override
    public Action decideAction(GameState gm, Player player) {
        StrategyVisitor visitor = new StrategyVisitor();
        StrategyContext context = new StrategyContext(gm,player);
        return visitor.visit(ast,context);

    }
}