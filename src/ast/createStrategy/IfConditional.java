package ast.createStrategy;

import ast.createStrategy.action.CompositeAction;
import ast.createStrategy.condition.CompositeCondition;
import ast.Node;
import visitor.PokerVisitor;

public class IfConditional extends Node {
    private final CompositeCondition conditions;
    private final CompositeAction actions;

    public IfConditional(CompositeCondition conditions, CompositeAction actions) {
        this.conditions = conditions;
        this.actions = actions;
    }

    public CompositeCondition getConditions() {
        return conditions;
    }

    public CompositeAction getActions() {
        return actions;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
