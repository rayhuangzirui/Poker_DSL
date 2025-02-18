package ast.CreateStrategy.condition;

import visitor.PokerVisitor;

public class GT extends Operator {
    public GT() {
        super(">");
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
