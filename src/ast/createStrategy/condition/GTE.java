package ast.createStrategy.condition;

import visitor.PokerVisitor;

public class GTE extends Operator {
    public GTE() {
        super(">=");
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
