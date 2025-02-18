package ast;
import visitor.PokerVisitor;

import java.util.List;

public class ElseIfConditional extends IfConditional {
    public ElseIfConditional(List<Condition> conditions, List<Action> actions) {
        super(conditions, actions);
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
