package ast.CreateHand.handConfig;

import visitor.PokerVisitor;

import java.util.List;

public class CommunityCards extends Flop {
    public CommunityCards(List<String> cards) {
        super(cards);
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
