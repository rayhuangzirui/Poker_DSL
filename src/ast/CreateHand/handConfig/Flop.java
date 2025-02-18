package ast.CreateHand.handConfig;

import visitor.PokerVisitor;

import java.util.List;

public class Flop extends HandConfig {
    private final List<String> cards;

    public Flop(List<String> cards) {
        this.cards = cards;
    }

    public List<String> getCards() {
        return cards;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
