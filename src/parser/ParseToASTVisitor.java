package parser;

import ast.*;
import ast.Node;
import ast.createPlayer.Attribute;
import ast.createPlayer.CreatePlayer;
import ast.createStrategy.CreateStrategy;
import ast.createStrategy.IfConditional;
import ast.createStrategy.action.ActionNode;
import ast.createStrategy.action.CompositeAction;
import ast.createStrategy.condition.*;

import java.util.ArrayList;
import java.util.List;

public class ParseToASTVisitor extends PokerParserBaseVisitor<Node> {
    @Override
    public Program visitProgram(PokerParser.ProgramContext ctx) {
        List<Statement> statements = new ArrayList<>();
        for (PokerParser.StatementContext statementContext : ctx.statement()) {
            statements.add(visitStatement(statementContext));
        }
        return new Program(statements);
    }

    @Override
    public Statement visitStatement(PokerParser.StatementContext ctx) {
        return (Statement) visitChildren(ctx);
    }

    @Override
    public CreatePlayer visitCreatePlayer(PokerParser.CreatePlayerContext ctx) {
        String playerName = ctx.playerName().getText();
        List<Attribute> attributes = new ArrayList<>();
        if (ctx.defineAttribute() != null) {
            for (PokerParser.DefineAttributeContext attributeContext : ctx.defineAttribute()) {
                attributes.add(visitDefineAttribute(attributeContext));
            }
        }
        return new CreatePlayer(playerName, attributes);
    }

    @Override
    public Attribute visitDefineAttribute(PokerParser.DefineAttributeContext ctx) {
        String attributeName = ctx.attribute().getText();
        int attributeValue = Integer.parseInt(ctx.NUMBER().getText());
        return new Attribute(attributeName, attributeValue);
    }


    @Override
    public CreateStrategy visitCreateStrategy(PokerParser.CreateStrategyContext ctx) {
        String strategyName = ctx.strategyName().getText();
        // Block statements: if, else-if, else
        IfConditional ifConditional = ;

    }

    @Override
    public IfConditional visitIfConditional(PokerParser.IfConditionalContext ctx) {
        return new IfConditional(visitCompositeCondition(ctx.compositeCondition()), visitCompositeAction(ctx.actionBlock()));
    }

    @Override
    public CompositeCondition visitCompositeCondition(PokerParser.CompositeConditionContext ctx) {
        List<Condition> conditions = new ArrayList<>();
        // Add all conditions to the list
        for (PokerParser.ConditionContext conditionContext : ctx.condition()) {
            conditions.add(visitCondition(conditionContext));
        }

        // determine if the conditions are connected by AND or OR
        if (ctx.logicalOperator() != null) {
            return new CompositeCondition(conditions.get(0), conditions.get(1), ctx.logicalOperator().getText());
        } else {
            return new CompositeCondition(conditions.get(0));
        }
    }

    @Override
    public Condition visitCondition(PokerParser.ConditionContext ctx) {
        Attribute attribute = new Attribute(ctx.attribute().getText(), 0);

        // Determine the operator from the OperatorContext
        Operator operator = visitOperator(ctx.operator());

        // Determine the value from the NUMBER context
        int value = Integer.parseInt(ctx.NUMBER().getText());
        return new Condition(attribute, operator, value);

    }

    @Override
    public Operator visitOperator(PokerParser.OperatorContext ctx) {
        String operator = ctx.getText();
        return switch (operator) {
            case ">" -> new GT();
            case "<" -> new LT();
            case ">=" -> new GTE();
            case "<=" -> new LTE();
            case "==" -> new EQ();
            case "!=" -> new NEQ();
            default -> null; // Should never happen or throw an exception
        };
    }

    @Override
    public CompositeAction visitCompositeAction(PokerParser.CompositeActionContext ctx) {
        List<ActionNode> actions = new ArrayList<>();
        for (PokerParser.ActionContext actionContext : ctx.action()) {
            actions.add(visitAction(actionContext));
        }

        // determine if the actions are connected by OR
        if (ctx.OR_() != null) {
            return new CompositeAction(actions, CompositeAction.LogicalOperator.OR);
        } else {
            return new CompositeAction(actions.get(0));
        }
    }

    @Override
    public ActionNode visitAction(PokerParser.ActionContext ctx) {
        return new ActionNode(ctx.getText());
    }

}
