package ast.CreateHand.handConfig;

import visitor.PokerVisitor;

public class River extends Turn {
    public River(String card) {
        super(card);
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
