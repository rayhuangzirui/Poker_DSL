package visitor;

import ast.createStrategy.CreateStrategy;
import ast.createStrategy.ElseIfConditional;
import ast.createStrategy.ElseStatement;
import ast.createStrategy.IfConditional;
import ast.createStrategy.action.ActionNode;
import ast.createStrategy.action.CompositeAction;
import libs.Action;
import libs.Bet;
import libs.Call;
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

       // If no valid action is in this CompositeAction, return a fold as default action
       return new Fold();
    }

    /**
     * Visit the ActionNode and return the action that should be taken
     * @param actionNode the ActionNode to visit
     * @param context the StrategyContext, containing the GameState and Player (used for getting attributes)
     * @return the valid actual action that takes with actual amount. Or null if the action is invalid
     */
    @Override
    public Action visit(ActionNode actionNode, StrategyContext context) {

        // If the action is calling another Strategy, visit that Strategy node and return the action that Strategy decides
        if (actionNode.getActionName().equalsIgnoreCase("use")) {
            // TODO Calvin, Matthew commented this out to get tests to run
//            return actionNode.getCreateStrategy().accept(this, context);
        }

        // If it represents an Action, assemble the action and return the actual action from the context
        Action action = assmbleAction(actionNode);
        return actualAction(action, context);
    }

    /**
     * Return the actual action that should be taken with the actual amount, with respect to the GameState and Player
     * @param action the user defined action to be taken
     * @param context the StrategyContext, containing the GameState and Player (used for getting attributes)
     * @return the actual action that should be taken with the actual amount, or null if the action is invalid
     */
    private Action actualAction(Action action, StrategyContext context) {
        // TODO
        return new Fold();
    }

    /**
     * Assemble the action represented by the ActionNode
     * @param actionNode the ActionNode to assemble the action from.
     *                   Require that the actionNode is not USE Strategy type (see ActionNode.java)
     *                   Assumes the ActionNode represent a valid action of either Call, Bet or Fold
     * @return the assembled Action.
     */
    private Action assmbleAction(ActionNode actionNode) {
        String name = actionNode.getActionName();
        int value = actionNode.getValue();
        if (name.equalsIgnoreCase("call")) {
            return new Call(value);
        }
        if (name.equalsIgnoreCase("bet")) {
            return new Bet(value);
        }

        return new Fold();
    }


}
