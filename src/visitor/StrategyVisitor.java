package visitor;

import ast.createStrategy.CreateStrategy;
import ast.createStrategy.ElseIfConditional;
import ast.createStrategy.ElseStatement;
import ast.createStrategy.IfConditional;
import ast.createStrategy.action.ActionNode;
import ast.createStrategy.action.CompositeAction;
import ast.createStrategy.action.Expression;
import ast.createStrategy.condition.CompositeCondition;
import evaluator.EvaluatorContext;
import libs.*;
import player.Player;
import strategy.IStrategy;

import java.util.List;

public class StrategyVisitor extends PokerBaseVisitor<StrategyVisitor.StrategyContext, Action> {
    public record StrategyContext (GameState gameState, Player player, int playerIndex) {}

    /**
     * Visit the CreateStrategy node and return the action that should be taken
     * @param root the CreateStrategy node
     * @param context the StrategyContext, containing the GameState and Player (used for getting attributes)
     * @return the action that should be taken
     */
    @Override
    public Action visit(CreateStrategy root, StrategyContext context) {
        // check if the root is an action instead of conditional
        if (root.getCompositeAction() != null) {
            return root.getCompositeAction().accept(this, context);
        }


        Action i = root.getIfConditional().accept(this, context);
        if (i != null) {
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
        if (checkCondition(ifConditional.getConditions(), context)) {
            return ifConditional.getActions().accept(this, context);
        }

        return null;
    }

    @Override
    public Action visit(ElseIfConditional elseIfConditional, StrategyContext context) {
        if (checkCondition(elseIfConditional.getConditions(), context)) {
            return elseIfConditional.getActions().accept(this, context);
        }

        return null;
    }

    private Boolean checkCondition(CompositeCondition compositeCondition, StrategyContext context) {
        StrategyConditionVisitor conditionalVisitor = new StrategyConditionVisitor();
        return compositeCondition.accept(conditionalVisitor, new StrategyConditionVisitor.ConditionContext(null, null, context.player(), context.gameState(), context.playerIndex()));
    }

    @Override
    public Action visit(ElseStatement elseStatement, StrategyContext context) {
        return elseStatement.getActions().accept(this, context);
    }

    @Override
    public Action visit(CompositeAction compositeAction, StrategyContext context) {
        Action action = getAction(compositeAction, context);
        if (action != null) return action;

        // If no valid action is in this CompositeAction, return a fold as default action
       return new Fold();
    }

    private Action getAction(CompositeAction compositeAction, StrategyContext context) {
        for (ActionNode actionNode : compositeAction.getActions()) {
             Action action = actionNode.accept(this, context);
             if (action != null) {
                 return action;
             }
         }
        return null;
    }

    /**
     * Visit the ActionNode and return the action that should be taken
     * @param actionNode the ActionNode to visit
     * @param context the StrategyContext, containing the GameState and Player (used for getting attributes)
     * @return the valid action that takes Or null if the action is invalid
     */
    @Override
    public Action visit(ActionNode actionNode, StrategyContext context) {
        String actionName = actionNode.getActionName().strip();

        if (actionName.equalsIgnoreCase("set")) {
            String attributeName = actionNode.getAttributeName().strip();
            Expression expression = actionNode.getExpression();
            Player player = context.player();

            if (expression == null) {
                player.addAttribute(attributeName, actionNode.getValue());
            } else {
                StrategyExpressionVisitor expressionVisitor = new StrategyExpressionVisitor();

                Integer expressionValue = expression.accept(expressionVisitor, new StrategyExpressionVisitor.ExpressionContext(context.gameState(), context.player(), context.playerIndex()));

                if (expressionValue != null) {
                    player.addAttribute(attributeName, expressionValue);
                }
            }

            return null;
        }


        // If the action is calling another Strategy, visit that Strategy node and return the action that Strategy decides
        if (actionName.equalsIgnoreCase("use")) {
            IStrategy referencedStrategy = EvaluatorContext.strategies.get(actionNode.getStrategyName());

            // If referencing non-existing strategy, return a fold as default action
            if (referencedStrategy == null) {
                return new Fold();
            }

            return referencedStrategy.decideAction(context.gameState(), context.player(), context.playerIndex());
        }

        // If it represents an Action, assemble the action and return the action from the context
        Action action = assmbleAction(actionNode);
        return validAction(action, context);
    }

    /**
     * Given a user defined action, check if the action is valid based on the context
     * @param action the user defined action to be taken
     * @param context the StrategyContext, containing the GameState and Player (used for getting attributes)
     * @return the action that takes Or null if the action is invalid
     */
    private Action validAction(Action action, StrategyContext context) {
        GameState gameState = context.gameState();
        float gameBet = gameState.getCurrentBet();
        float playerBalance = gameState.getBalance(context.playerIndex());

        if (action instanceof Bet) {
            float betAmount = ((Bet) action).getAmount();
            if (betAmount < gameBet) {
                return null;
            } else if (betAmount == gameBet) {
                return new Call(gameBet);
            }
            if (betAmount >= playerBalance) {
                return new AllIn();
            }
        } else if (action instanceof Call) {
            float callAmount = ((Call) action).getAmount();
            if (callAmount == -1) {
                return action;
            }
            if (callAmount < gameBet) {
                return null;
            }
            if (callAmount > playerBalance) {
                return new Call(playerBalance);
            }
        }

        return action;
    }

    /**
     * Assemble the action represented by the ActionNode
     * @param actionNode the ActionNode to assemble the action from.
     *                   Require that the actionNode is not USE Strategy type (see ActionNode.java)
     *                   Assumes the ActionNode represent a valid action of either Call, Bet or Fold
     * @return the assembled Action.
     */
    private Action assmbleAction(ActionNode actionNode) {
        String name = actionNode.getActionName().strip();
        int value = actionNode.getValue();
        if (name.equalsIgnoreCase("call")) {
            return new Call(value);
        }else if (name.equalsIgnoreCase("bet")) {
            return new Bet(value);
        }else if (name.equalsIgnoreCase("allin")) {
            return new AllIn();
        }

        return new Fold();
    }
}
