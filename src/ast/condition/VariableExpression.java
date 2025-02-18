package ast.condition;

import visitor.PokerVisitor;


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
    public <T, U> U accept(PokerVisitor<T, U> pokerVisitor, T param) {
        return pokerVisitor.visit(this, param);
    }
}
