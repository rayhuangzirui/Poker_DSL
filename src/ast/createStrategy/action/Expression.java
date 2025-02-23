package ast.createStrategy.action;

import ast.Node;
import visitor.PokerVisitor;

public class Expression extends Node {
    public enum ArithmeticOperator {
        ADD, SUB, MUL, DIV
    }

    private final String attributeName;
    private final ArithmeticOperator operator;
    private final int value;

    public Expression(String attributeName, ArithmeticOperator operator, int value) {
        this.attributeName = attributeName;
        this.operator = operator;
        this.value = value;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public ArithmeticOperator getOperator() {
        return operator;
    }

    public int getValue() {
        return value;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }

}
