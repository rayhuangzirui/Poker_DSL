package ast.createHand.handConfig;

import evaluator.EvaluatorContext;
import evaluator.HandConfigVisitor;
import visitor.PokerVisitor;

import java.util.List;
import java.util.Map;

public class HoleCards extends HandConfig {
    private final Map<String, List<String>> playerHands;

    public HoleCards(Map<String, List<String>> playerHands) {
        this.playerHands = playerHands;
    }

    public Map<String, List<String>> getPlayerHands() {
        return playerHands;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }


}
