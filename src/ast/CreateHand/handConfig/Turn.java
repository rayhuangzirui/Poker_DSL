package ast.CreateHand.handConfig;

import visitor.PokerVisitor;

public class Turn extends HandConfig {
    private final String turnCard;

    public Turn(String turnCard) {
        this.turnCard = turnCard;
    }

    public String getTurnCard() {
        return turnCard;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
