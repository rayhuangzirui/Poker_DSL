package ast.simulateGames;

import ast.createPlayer.Attribute;
import visitor.PokerVisitor;

public class EndCondition extends Attribute {
    public EndCondition(String name, int value) {
        super(name, value);
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }

}
