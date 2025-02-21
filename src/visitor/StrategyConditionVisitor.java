package visitor;

import ast.createPlayer.Attribute;
import ast.createStrategy.condition.*;
import ast.createStrategy.condition.CompositeCondition.LogicalOperator;
import libs.GameState;
import player.Player;

import java.util.List;

public class StrategyConditionVisitor extends PokerBaseVisitor<StrategyConditionVisitor.ConditionContext, Boolean> {

    public record ConditionContext(Attribute attribute, Integer value, Player player, GameState gameState, int playerIndex) {}

    public enum BuiltInProperties {
        STRENGTH, BALANCE, POTSIZE, CURRENTBET, POSITION, PROB;
    }

    @Override
    public Boolean visit(CompositeCondition conditions, ConditionContext context) {
        LogicalOperator operator = conditions.getLogicalOperator();
        if (operator == null) {
            return conditions.getLeft().accept(this, context);
        } else if (operator == LogicalOperator.AND) {
            return conditions.getLeft().accept(this, context) && conditions.getRight().accept(this, context);
        } else {
            return conditions.getLeft().accept(this, context) || conditions.getRight().accept(this, context);
        }
    }


    @Override
    public Boolean visit(Condition condition, ConditionContext context) {
        return condition.getOperator().accept(this, new ConditionContext(condition.getAttribute(), condition.getValue(), context.player(), context.gameState(), context.playerIndex()));
    }

    @Override
    public Boolean visit(EQ eq, ConditionContext context) {
        String attributeName = context.attribute().getName();
        int value = context.value();
        Player player = context.player();
        GameState gameState = context.gameState();


        // If the attribute is found in the player attribute, return the comparison result (case-sensitive)
        Integer attributeValuePlayer = player.getAttribute(attributeName);
        if (attributeValuePlayer != null) {
            return attributeValuePlayer == value;
        }

        // compares the name with built-in properties
        if (attributeName.equals(BuiltInProperties.STRENGTH.toString())) {
            return gameState.calcStrength(context.playerIndex) == value;
        } else if (attributeName.equals(BuiltInProperties.BALANCE.toString())) {
            return gameState.getBalance(context.playerIndex()) == value;
        } else if (attributeName.equals(BuiltInProperties.POTSIZE.toString())) {
            return gameState.getPot() == value;
        } else if (attributeName.equals(BuiltInProperties.CURRENTBET.toString())) {
            return gameState.getCurrentBet() == value;
        } else if (attributeName.equals(BuiltInProperties.POSITION.toString())) {
            return context.playerIndex() == value;
        } else if (attributeName.equals(BuiltInProperties.PROB.toString())) {
            return Math.random() == value;
        }

        // Check again in the player attributes, but this time case-insensitive
        attributeValuePlayer = player.getAttribute(attributeName.toLowerCase());
        if (attributeValuePlayer != null) {
            return attributeValuePlayer == value;
        }


        // If the attribute is not defined return false as default
        return false;
    }

    @Override
    public Boolean visit(GT gt, ConditionContext context) {
        //TODO
        return true;
    }

    @Override
    public Boolean visit(GTE gte, ConditionContext context) {
        //TODO
        return true;
    }

    @Override
    public Boolean visit(LT lt, ConditionContext context) {
        //TODO
        return true;
    }

    @Override
    public Boolean visit(LTE lte, ConditionContext context) {
        //TODO
        return true;
    }

    @Override
    public Boolean visit(NEQ neq, ConditionContext context) {
        //TODO
        return true;
    }

}
