package ast.createStrategy.action;

import ast.createStrategy.CreateStrategy;
import ast.Node;
import visitor.PokerVisitor;

public class ActionNode extends Node {
    private final String actionName;
    private final int value;
    private final String strategyName;
    private final String attributeName;
    private final Expression expression;
    private final String Any = "any";

    // Constructor for Bet and Call with a number, -1 for any
    public ActionNode(String actionName, int value) {
        this.actionName = actionName;
        this.value = value;
        this.strategyName = null;
        this.attributeName = null;
        this.expression = null;
    }

    // For Fold and ALL-IN
    public ActionNode(String actionName) {
        this.actionName = actionName;
        this.value = 0;
        this.strategyName = null;
        this.attributeName = null;
        this.expression = null;
    }

    // For USE Strategy
    public ActionNode(String actionName, String strategyName) {
        this.actionName = actionName; // USE
        this.attributeName = null;
        this.value = 0;
        this.strategyName = strategyName;
        this.expression = null;
    }

    // For SET (attributeName, value)
    public ActionNode(String actionName, String attributeName, int value) {
        this.actionName = actionName; // SET
        this.value = value;
        this.strategyName = null;
        this.attributeName = attributeName;
        this.expression = null;
    }

    // For SET (attributeName, expression)
    public ActionNode(String actionName, String attributeName, Expression expression) {
        this.actionName = actionName; // SET
        this.value = 0;
        this.strategyName = null;
        this.attributeName = attributeName;
        this.expression = expression;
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

    public String getAttributeName() {
        return attributeName;
    }

    public Expression getExpression() {
        return expression;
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
