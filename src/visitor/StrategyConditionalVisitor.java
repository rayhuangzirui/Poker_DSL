package visitor;

import ast.createStrategy.condition.CompositeCondition;
import ast.createStrategy.condition.CompositeCondition.LogicalOperator;
import ast.createStrategy.condition.Condition;
import ast.createStrategy.condition.Operator;
import strategy.StrategyContext;



public class StrategyConditionalVisitor extends PokerBaseVisitor<StrategyContext, Boolean> {

    @Override
    public Boolean visit(CompositeCondition conditions, StrategyContext context) {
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
    public Boolean visit(Condition condition, StrategyContext context) {
        // TODO
        Operator operator = condition.getOperator();
        return true;
    }

}
