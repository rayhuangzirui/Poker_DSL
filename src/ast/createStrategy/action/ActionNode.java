package ast.createStrategy.action;

import ast.createStrategy.CreateStrategy;
import ast.Node;
import visitor.PokerVisitor;

public class ActionNode extends Node {
    private final String actionName;
    private final int value;
    private final CreateStrategy createStrategy;
    private final String Any = "any";

    // Constructor for Bet and Call with a number
    public ActionNode(String actionName, int value) {
        this.actionName = actionName;
        this.value = value;
        this.createStrategy = null;
    }

    // For Fold and Call any
    public ActionNode(String actionName) {
        this.actionName = actionName;
        this.value = 0;
        this.createStrategy = null;
    }

    // For USE Strategy
    public ActionNode(String actionName, CreateStrategy createStrategy) {
        this.actionName = actionName; // USE
        this.value = 0;
        this.createStrategy = createStrategy;
    }

    public String getActionName() {
        return actionName;
    }

    public int getValue() {
        return value;
    }

    public CreateStrategy getCreateStrategy() {
        return createStrategy;
    }


    // Call any, action name is Call and value is any
    public boolean isAny() {
        return actionName.equals("Call") && value == 0;

    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
