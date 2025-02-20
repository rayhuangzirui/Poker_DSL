package visitor;

import ast.createStrategy.CreateStrategy;
import ast.createStrategy.ElseIfConditional;
import ast.createStrategy.ElseStatement;
import ast.createStrategy.IfConditional;
import ast.createStrategy.condition.CompositeCondition;
import libs.Action;
import strategy.StrategyContext;

public class StrategyVisitor extends PokerBaseVisitor<StrategyContext, Action> {

    /**
     * Visit the CreateStrategy node and return the action that should be taken
     * @param cs the CreateStrategy node
     * @param context the StrategyContext, containing the GameState and Player (used for getting attributes)
     * @return the action that should be taken, or null if the strategy does not return an action
     */
    @Override
    public Action visit(CreateStrategy cs, StrategyContext context) {
        Action i = cs.getIfConditional().accept(this, context);
        if ( i != null) {
            return i;
        }

        for (ElseIfConditional elif : cs.getElseIfConditionals()) {
            Action ei = elif.accept(this, context);
            if (ei != null) {
                return ei;
            }
        }

        return cs.getElseStatement().accept(this, context);
    }

    @Override
    public Action visit(IfConditional ifConditional, StrategyContext context) {
        return null;
    }

    @Override
    public Action visit(ElseIfConditional elseIfConditional, StrategyContext context) {
        return null;
    }

    @Override
    public Action visit(ElseStatement elseStatement, StrategyContext context) {
        return null;
    }


}
