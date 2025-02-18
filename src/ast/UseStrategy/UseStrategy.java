package ast.UseStrategy;

import ast.Statement;
import visitor.PokerVisitor;

public class UseStrategy extends Statement {
    private final String PlayerName;
    private final String StrategyName;

    public UseStrategy(String PlayerName, String StrategyName) {
        this.PlayerName = PlayerName;
        this.StrategyName = StrategyName;
    }

    public String getPlayerName() {
        return PlayerName;
    }

    public String getStrategyName() {
        return StrategyName;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
