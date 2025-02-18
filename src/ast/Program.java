package ast;

public class Program extends Node {
    private final PlayerStrategy strategy;

    public Program(PlayerStrategy strategy) {
        this.strategy = strategy;
    }

    public PlayerStrategy getStrategy() {
        return strategy;
    }

    @Override
    public <T, U> U accept(StrategyVisitor<T,U> v, T param) {
        return v.visit(this, param);
    }

}
