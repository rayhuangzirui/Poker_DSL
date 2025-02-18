package ast.createStrategy.condition;

import ast.createPlayer.Attribute;
import ast.Node;
import visitor.PokerVisitor;

public class Condition extends Node {
    private final Attribute attribute;
    private final Operator operator;
    private final int value;

    public Condition(Attribute attribute, Operator operator, int value) {
        this.attribute = attribute;
        this.operator = operator;
        this.value = value;
    }


    public Attribute getAttribute() {
        return attribute;
    }

    public String getAttributeName() {
        return attribute.getName();
    }

    public Operator getOperator() {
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
