package visitor;

import ast.createStrategy.action.Expression;
import libs.GameState;
import player.Player;
import ast.createStrategy.action.Expression.ArithmeticOperator;

public class StrategyExpressionVisitor extends PokerBaseVisitor<StrategyExpressionVisitor.ExpressionContext, Integer>{
    public record ExpressionContext(GameState gameState, Player player, int playerIndex) {}

    @Override
    public Integer visit(Expression expression, ExpressionContext context) {
        String attributeName = expression.getAttributeName().strip();
        Integer attributeValue = context.player().getAttribute(attributeName);
        GameState gameState = context.gameState();
        ArithmeticOperator operator = expression.getOperator();
        int value = expression.getValue();

        // TODO: Int Float refactor
        if (attributeValue == null) {
            if (attributeName.equals(StrategyConditionVisitor.BuiltInProperties.STRENGTH.toString())) {
                attributeValue = (int) gameState.calcStrength(context.playerIndex());
            } else if (attributeName.equals(StrategyConditionVisitor.BuiltInProperties.BALANCE.toString())) {
                attributeValue = (int) gameState.getBalance(context.playerIndex());
            } else if (attributeName.equals(StrategyConditionVisitor.BuiltInProperties.POTSIZE.toString())) {
                attributeValue = (int) gameState.getPot();
            } else if (attributeName.equals(StrategyConditionVisitor.BuiltInProperties.CURRENTBET.toString())) {
                attributeValue = (int) gameState.getCurrentBet();
            } else if (attributeName.equals(StrategyConditionVisitor.BuiltInProperties.POSITION.toString())) {
                attributeValue = context.playerIndex();
            } else if (attributeName.equals(StrategyConditionVisitor.BuiltInProperties.PROB.toString())) {
                attributeValue = (int) (Math.random() * 100);
            }
        }

        if (attributeValue != null) {
            if (operator == ArithmeticOperator.ADD) {
                return attributeValue + value;
            } else if (operator == ArithmeticOperator.SUB) {
                return attributeValue - value;
            } else if (operator == ArithmeticOperator.MUL) {
                return attributeValue * value;
            } else if (operator == ArithmeticOperator.DIV) {
                return attributeValue / value;
            }
        }

        return null;
    }
}
