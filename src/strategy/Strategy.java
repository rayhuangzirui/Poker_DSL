package strategy;



import ast.createStrategy.CreateStrategy;

import libs.Action;
import libs.GameState;
import player.Player;
import visitor.StrategyVisitor;

import java.util.List;


public class Strategy implements IStrategy {
    CreateStrategy ast;
    String name;

    public Strategy(CreateStrategy ast) {
        this.ast = ast;
        this.name = ast.getStrategyName();
    }

    @Override
    public Action decideAction(GameState gm, Player player, List<IStrategy> referencedStrategies) {
        StrategyVisitor visitor = new StrategyVisitor();
        StrategyVisitor.StrategyContext context = new StrategyVisitor.StrategyContext(gm,player,referencedStrategies);
        return visitor.visit(ast,context);

    }
}