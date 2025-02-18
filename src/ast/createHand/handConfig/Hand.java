package ast.createHand.handConfig;

import ast.Node;
import visitor.PokerVisitor;

import java.util.List;

public class Hand extends Node {
    private final String playerName;
    private final List<String> cards;

    public Hand(String playerName, List<String> cards) {
        this.playerName = playerName;
        this.cards = cards;
    }

    public String getPlayerName() {
        return playerName;
    }

    public List<String> getCards() {
        return cards;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
