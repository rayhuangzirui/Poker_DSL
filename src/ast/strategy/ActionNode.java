package ast.strategy;

import ast.StrategyVisitor;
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
    public <T, U> U accept(StrategyVisitor<T, U> v, T param) {
        return v.visit(this, param);
    }
}
