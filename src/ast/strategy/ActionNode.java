package ast.strategy;

import visitor.PokerVisitor;
import libs.Action;

public class ActionNode extends Logic {
    private final Action action;

    public ActionNode(Action action) {
        this.action = action;
    }

    public Action getAction() {
        return action;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T param) {
        return v.visit(this, param);
    }
}
