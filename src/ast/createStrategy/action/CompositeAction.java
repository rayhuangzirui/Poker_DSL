package ast.createStrategy.action;

import visitor.PokerVisitor;

import java.util.List;

public class CompositeAction extends Action {
    public enum LogicalOperator {
        OR
    }

    private final List<Action> actions;
    private final LogicalOperator operator;

    public CompositeAction(List<Action> actions, LogicalOperator operator) {
        super(null);
        this.actions = actions;
        this.operator = operator;
    }

    // only one action
    public CompositeAction(Action action) {
        super(null);
        this.actions = List.of(action);
        this.operator = null;
    }

    public List<Action> getActions() {
        return actions;
    }

    public LogicalOperator getOperator() {
        return operator;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }

}
