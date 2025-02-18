package ast.SimulateHand;

import ast.Statement;
import visitor.PokerVisitor;

public class SimulateHands extends Statement {
    private final String handName;
    private final int numHands;

    public SimulateHands(String handName, int numHands) {
        this.handName = handName;
        this.numHands = numHands;
    }

    public String getHandName() {
        return handName;
    }

    public int getNumHands() {
        return numHands;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
