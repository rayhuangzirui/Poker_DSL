package visitor;

import ast.createPlayer.Attribute;
import ast.createStrategy.condition.*;
import ast.createStrategy.condition.CompositeCondition.LogicalOperator;
import libs.GameState;
import player.Player;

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
        Operator operator = condition.getOperator();
        return true;
    }

    @Override
    public Boolean visit(EQ eq, ConditionContext context) {
        //TODO
        String attributeName = context.attribute.getName();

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

    /**
     * Lookup the value of an attribute for a player
     * @param attributeName the name of the attribute looking for
     * @param player the player object
     * @return the value of the attribute, null if not found
     */
    private Integer lookupAttributePlayer(String attributeName, Player player) {
        //TODO
        return 1;
    }

}
