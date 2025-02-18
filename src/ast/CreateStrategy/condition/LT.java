package ast.CreateStrategy.condition;

import visitor.PokerVisitor;

public class LT extends Operator {
    public LT() {
        super("<");
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
