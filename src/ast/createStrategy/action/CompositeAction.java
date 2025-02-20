package ast.createStrategy.action;

import visitor.PokerVisitor;

import java.util.List;

public class CompositeAction extends ActionNode {
    public enum LogicalOperator {
        OR
    }

    private final List<ActionNode> actions;
    private final LogicalOperator operator;

    public CompositeAction(List<ActionNode> actions, LogicalOperator operator) {
        super(null);
        this.actions = actions;
        this.operator = operator;
    }

    public List<ActionNode> getActions() {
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
