package ast.createStrategy;

import ast.createStrategy.action.CompositeAction;
import visitor.PokerVisitor;


public class ElseStatement extends IfConditional {
    public ElseStatement(CompositeAction actions) {
        super(null, actions);
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
