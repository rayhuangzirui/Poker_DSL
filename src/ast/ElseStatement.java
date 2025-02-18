package ast;

import visitor.PokerVisitor;

import java.util.List;

public class ElseStatement extends IfConditional {
    public ElseStatement(List<Action> actions) {
        super(null, actions);
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
