package ast.CreateStrategy;
import ast.CreateStrategy.action.CompositeAction;
import ast.CreateStrategy.condition.CompositeCondition;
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
