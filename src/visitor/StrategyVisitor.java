package visitor;

import ast.createStrategy.CreateStrategy;
import ast.createStrategy.ElseIfConditional;
import ast.createStrategy.ElseStatement;
import ast.createStrategy.IfConditional;
import ast.createStrategy.action.ActionNode;
import ast.createStrategy.action.CompositeAction;
import libs.Action;
import libs.Fold;
import strategy.StrategyContext;

import java.util.List;

public class StrategyVisitor extends PokerBaseVisitor<StrategyContext, Action> {

    /**
     * Visit the CreateStrategy node and return the action that should be taken
     * @param root the CreateStrategy node
     * @param context the StrategyContext, containing the GameState and Player (used for getting attributes)
     * @return the action that should be taken
     */
    @Override
    public Action visit(CreateStrategy root, StrategyContext context) {
        Action i = root.getIfConditional().accept(this, context);
        if ( i != null) {
            return i;
        }

        List<ElseIfConditional> elifs = root.getElseIfConditionals();
        if (elifs != null) {
            for (ElseIfConditional elif : elifs) {
                Action ei = elif.accept(this, context);
                if (ei != null) {
                    return ei;
                }
            }
        }

        ElseStatement el = root.getElseStatement();
        if (el != null) {
            Action e = el.accept(this, context);
            if ( e != null) {
                return e;
            }
        }


        return new Fold();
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
       for (ActionNode actionNode : compositeAction.getActions()) {
            Action action = actionNode.accept(this, context);
            if (action != null) {
                return action;
            }
        }

       // If no action is returned, return a fold as default action
       return new Fold();
    }

    @Override
    public Action visit(ActionNode actionNode, StrategyContext context) {
        if (isValidAction(actionNode, context)) {
            return assmbleAction(actionNode);
        }

        return null;
    }

    private boolean isValidAction(ActionNode actionNode, StrategyContext context) {
        // TODO
        return true;
    }

    private Action assmbleAction(ActionNode actionNode) {

        return null;
    }


}
