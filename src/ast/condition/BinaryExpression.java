package ast.condition;

import ast.Visitor;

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
    public <T, U> U accept(Visitor<T, U> visitor, T param) {
        return visitor.visit(this, param);
    }
}
