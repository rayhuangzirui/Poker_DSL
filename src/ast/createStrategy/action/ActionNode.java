package ast.createStrategy.action;

import ast.createStrategy.CreateStrategy;
import ast.Node;
import visitor.PokerVisitor;

public class ActionNode extends Node {
    private final String actionName;
    private final int value;
    private final String strategyName;
    private final String Any = "any";

    // Constructor for Bet and Call with a number, -1 for any
    public ActionNode(String actionName, int value) {
        this.actionName = actionName;
        this.value = value;
        this.strategyName = null;
    }

    // For Fold
    public ActionNode(String actionName) {
        this.actionName = actionName;
        this.value = 0;
        this.strategyName = null;
    }

    // For USE Strategy
    public ActionNode(String actionName, String strategyName) {
        this.actionName = actionName; // USE
        this.value = 0;
        this.strategyName = strategyName;
    }

    public String getActionName() {
        return actionName;
    }

    public int getValue() {
        return value;
    }

    public String getStrategyName() {
        return strategyName;
    }


    // Call any, action name is Call and value is any
    public boolean isAny() {
        return actionName.equals("Call") && value == -1;

    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
