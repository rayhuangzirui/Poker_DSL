package ast.createStrategy.condition;

import ast.Node;

public abstract class Operator extends Node {
    private final String operator;

    public Operator(String operator) {
        this.operator = operator;
    }

    public String getOperator() {
        return operator;
    }
}
