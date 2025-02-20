package visitor;

import ast.createPlayer.Attribute;
import ast.createStrategy.condition.CompositeCondition;
import ast.createStrategy.condition.CompositeCondition.LogicalOperator;
import ast.createStrategy.condition.Condition;
import ast.createStrategy.condition.Operator;
import libs.GameState;
import player.Player;

public class StrategyConditionalVisitor extends PokerBaseVisitor<StrategyConditionalVisitor.ConditionContext, Boolean> {

    public record ConditionContext(Attribute attribute, int value, Player player, GameState gameState) {}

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


}
