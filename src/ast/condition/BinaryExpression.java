package ast.condition;

import visitor.PokerVisitor;

import libs.Operator;


/**
 * This class is for operations, like add, compare, and, or, etc.
 */
public class BinaryExpression extends Expression {
    private final Expression left;
    private final Operator operator;
    private final Expression right;

    public BinaryExpression(Expression left, Operator operator, Expression right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    public Expression getLeft() {
        return left;
    }

    public Operator getOperator() {
        return operator;
    }

    public Expression getRight() {
        return right;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> pokerVisitor, T param) {
        return pokerVisitor.visit(this, param);
    }
}
