package ast.CreateStrategy.action;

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
