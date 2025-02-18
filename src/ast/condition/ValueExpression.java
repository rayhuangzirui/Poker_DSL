package ast.condition;

import visitor.Visitor;

/**
 * This class is for boolean and numeric constants
 */
public class ValueExpression extends Expression {
    private final Object value;

    public ValueExpression(Object value) {
        this.value = value;
    }

    public Object getValue() {
        return value;
    }

    @Override
    public <T, U> U accept(Visitor<T, U> visitor, T param) {
        return visitor.visit(this, param);
    }

}
