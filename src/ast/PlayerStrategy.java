package ast;

import ast.strategy.Logic;
import visitor.PokerVisitor;

import java.util.List;

public class PlayerStrategy extends Node{
    private final List<Logic> logics;

    public PlayerStrategy(List<Logic> logics) {
        this.logics = logics;
    }

    public List<Logic> getLogic() {
        return logics;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T param) {
        return v.visit(this, param);
    }
}
