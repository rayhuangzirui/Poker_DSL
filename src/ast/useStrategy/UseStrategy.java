package ast.useStrategy;

import ast.Statement;
import ast.createPlayer.CreatePlayer;
import ast.createStrategy.CreateStrategy;
import player.Player;
import visitor.PokerVisitor;

public class UseStrategy extends Statement {
    private final CreatePlayer Player;
    private final CreateStrategy Strategy;

    public UseStrategy(CreatePlayer Player, CreateStrategy Strategy) {
        this.Player = Player;
        this.Strategy = Strategy;
    }

    public CreatePlayer getCreatePlayer() {
        return Player;
    }

    public CreateStrategy getCreateStrategy() {
        return Strategy;
    }

    public String getPlayerName() {
        return Player.getName();
    }

    public String getStrategyName() {
        return Strategy.getStrategyName();
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
