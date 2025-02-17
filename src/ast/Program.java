package ast;

import ast.visitor.Visitor;

public class Program extends Node {
    private final PlayerStrategy strategy;

    public Program(PlayerStrategy strategy) {
        this.strategy = strategy;
    }

    public PlayerStrategy getStrategy() {
        return strategy;
    }

    @Override
    public <T, U> U accept(Visitor<T,U> v, T param) {
        return v.visit(this, param);
    }

}
