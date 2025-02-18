package ast.strategy;

import ast.StrategyVisitor;
import ast.condition.Expression;

import java.util.List;

public class ElseIf extends Logic {
    private final Expression condition;
    private final List<Logic> body;

    // body can be null
    public ElseIf(Expression condition, List<Logic> body) {
        this.condition = condition;
        this.body = body;
    }

    public Expression getCondition() {
        return condition;
    }

    public List<Logic> getBody() {
        return body;
    }

    @Override
    public <T, U> U accept(StrategyVisitor<T, U> v, T param) {
        return v.visit(this, param);
    }
}
