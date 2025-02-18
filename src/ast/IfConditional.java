package ast;

import visitor.PokerVisitor;

import java.util.List;

public class IfConditional extends Node {
    private final List<Condition> conditions;
    private final List<Action> actions;

    public IfConditional(List<Condition> conditions, List<Action> actions) {
        this.conditions = conditions;
        this.actions = actions;
    }

    public List<Condition> getConditions() {
        return conditions;
    }

    public List<Action> getActions() {
        return actions;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
