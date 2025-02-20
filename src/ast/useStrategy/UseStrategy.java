package ast.useStrategy;

import ast.Statement;
import visitor.PokerVisitor;

public class UseStrategy extends Statement {
    private final String playerName;
    private final String strategyName;

    public UseStrategy(String playerName, String strategyName) {
        this.playerName = playerName;
        this.strategyName = strategyName;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getStrategyName() {
        return strategyName;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
