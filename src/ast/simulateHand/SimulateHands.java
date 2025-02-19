package ast.simulateHand;

import ast.Statement;
import ast.createHand.CreateHand;
import visitor.PokerVisitor;

public class SimulateHands extends Statement {
    private final CreateHand createHand;
    private final int numHands;

    public SimulateHands(CreateHand createHand, int numHands) {
        this.createHand = createHand;
        this.numHands = numHands;
    }

    public CreateHand getCreateHand() {
        return createHand;
    }

    public String getHandName() {
        return createHand.getHandName();
    }

    public int getNumHands() {
        return numHands;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
