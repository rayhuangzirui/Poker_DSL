package visitor;

import ast.createPlayer.Attribute;
import ast.createStrategy.condition.*;
import ast.createStrategy.condition.CompositeCondition.LogicalOperator;
import libs.GameState;
import player.Player;

import java.util.List;

public class StrategyConditionVisitor extends PokerBaseVisitor<StrategyConditionVisitor.ConditionContext, Boolean> {

    public record ConditionContext(Attribute attribute, Integer value, Player player, GameState gameState) {}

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
        return condition.getOperator().accept(this, new ConditionContext(condition.getAttribute(), condition.getValue(), context.player(), context.gameState()));
    }

    @Override
    public Boolean visit(EQ eq, ConditionContext context) {
        String attributeName = context.attribute().getName();
        int value = context.value();
        Player player = context.player();
        GameState gameState = context.gameState();

        Integer attributeValuePlayer = player.getAttribute(attributeName);

        if (attributeValuePlayer != null) {
            return false;
        }

        return true;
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
