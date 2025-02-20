package visitor;

import ast.createStrategy.CreateStrategy;
import ast.createStrategy.ElseIfConditional;
import ast.createStrategy.ElseStatement;
import ast.createStrategy.IfConditional;
import ast.createStrategy.action.CompositeAction;
import libs.Action;
import strategy.StrategyContext;

public class StrategyVisitor extends PokerBaseVisitor<StrategyContext, Action> {

    /**
     * Visit the CreateStrategy node and return the action that should be taken
     * @param root the CreateStrategy node
     * @param context the StrategyContext, containing the GameState and Player (used for getting attributes)
     * @return the action that should be taken, or null if the strategy does not return an action
     */
    @Override
    public Action visit(CreateStrategy root, StrategyContext context) {
        Action i = root.getIfConditional().accept(this, context);
        if ( i != null) {
            return i;
        }

        for (ElseIfConditional elif : root.getElseIfConditionals()) {
            Action ei = elif.accept(this, context);
            if (ei != null) {
                return ei;
            }
        }

        return root.getElseStatement().accept(this, context);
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
        return elseStatement.getActions().accept(this, context);
    }

    @Override
    public Action visit(CompositeAction compositeAction, StrategyContext context) {
/*        for (Action action : compositeAction.getActions()) {
            Action a = action.accept(this, context);
            if (a != null) {
                return a;
            }
        }*/
    }


}
