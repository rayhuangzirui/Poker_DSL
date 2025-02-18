package ast.createStrategy;
import ast.createStrategy.action.CompositeAction;
import ast.createStrategy.condition.CompositeCondition;
import visitor.PokerVisitor;


public class ElseIfConditional extends IfConditional {
    public ElseIfConditional(CompositeCondition conditions, CompositeAction actions) {
        super(conditions, actions);
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
