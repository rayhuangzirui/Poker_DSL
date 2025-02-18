package ast.condition;

import ast.Visitor;


/**
 * This class is for variables that stores a value
 */
public class VariableExpression extends Expression {
    private final String name;

    public VariableExpression(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public <T, U> U accept(Visitor<T, U> visitor, T param) {
        return visitor.visit(this, param);
    }
}
