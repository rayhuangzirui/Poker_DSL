package ast.createStrategy.condition;

import visitor.PokerVisitor;

public class CompositeCondition extends Condition {
    public enum LogicalOperator {
        AND, OR
    }

    private final Condition left;
    private final Condition right;
    private final LogicalOperator logicalOperator;

    // Constructor for two conditions
    public CompositeCondition(Condition left, Condition right, String logicalOperator) {
        super(null, null, 0);
        this.left = left;
        this.right = right;
        this.logicalOperator = LogicalOperator.valueOf(logicalOperator.trim().toUpperCase()); // Convert to uppercase to match enum
    }

    // Constructor for single condition
    public CompositeCondition(Condition left) {
        super(null, null, 0);
        this.left = left;
        this.right = null;
        this.logicalOperator = null;
    }

    public Condition getLeft() {
        return left;
    }

    public Condition getRight() {
        return right;
    }

    public LogicalOperator getLogicalOperator() {
        return logicalOperator;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
