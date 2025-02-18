package ast.createHand.handConfig;

import visitor.PokerVisitor;

public class HoleCards extends HandConfig {
    private final Hand player1Hand;
    private final Hand player2Hand;

    public HoleCards(Hand player1Hand, Hand player2Hand) {
        this.player1Hand = player1Hand;
        this.player2Hand = player2Hand;
    }

    public Hand getPlayer1Hand() {
        return player1Hand;
    }

    public Hand getPlayer2Hand() {
        return player2Hand;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
