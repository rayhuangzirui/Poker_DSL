package parser;

import ast.*;
import ast.Node;
import ast.createGame.CreateGame;
import ast.createHand.CreateHand;
import ast.createHand.handConfig.*;
import ast.createPlayer.Attribute;
import ast.createPlayer.CreatePlayer;
import ast.createStrategy.CreateStrategy;
import ast.createStrategy.ElseIfConditional;
import ast.createStrategy.ElseStatement;
import ast.createStrategy.IfConditional;
import ast.createStrategy.action.ActionNode;
import ast.createStrategy.action.CompositeAction;
import ast.createStrategy.action.Expression;
import ast.createStrategy.condition.*;
import ast.report.Report;
import ast.simulateGames.EndCondition;
import ast.simulateGames.SimulateGames;
import ast.simulateHand.SimulateHands;
import ast.useStrategy.UseStrategy;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
        IfConditional ifConditional = visitIfConditional(ctx.blockStatement().ifConditional());
        List<ElseIfConditional> elseIfConditionals = new ArrayList<>();
        for (PokerParser.ElseIfConditionalContext elseIfConditionalContext : ctx.blockStatement().elseIfConditional()) {
            elseIfConditionals.add(visitElseIfConditional(elseIfConditionalContext));
        }

        ElseStatement elseStatement = visitElseStatement(ctx.blockStatement().elseStatement());


        if (ifConditional != null && elseIfConditionals.isEmpty() && elseStatement == null) {
            return new CreateStrategy(strategyName, ifConditional);
        } else if (ifConditional != null && elseIfConditionals.isEmpty() && elseStatement != null) {
            return new CreateStrategy(strategyName, ifConditional, elseStatement);
        } else if (ifConditional != null && !elseIfConditionals.isEmpty() && elseStatement != null) {
            return new CreateStrategy(strategyName, ifConditional, elseIfConditionals, elseStatement);
        } else if (ifConditional != null && !elseIfConditionals.isEmpty() && elseStatement == null) {
            return new CreateStrategy(strategyName, ifConditional, elseIfConditionals);
        } else { // Only composite action
            CompositeAction compositeAction = visitCompositeAction(ctx.compositeAction());
            return new CreateStrategy(strategyName, compositeAction);
        }
    }

    @Override
    public IfConditional visitIfConditional(PokerParser.IfConditionalContext ctx) {
        return new IfConditional(visitCompositeCondition(ctx.compositeCondition()), visitCompositeAction(ctx.compositeAction()));
    }

    @Override
    public ElseIfConditional visitElseIfConditional(PokerParser.ElseIfConditionalContext ctx) {
        return new ElseIfConditional(visitCompositeCondition(ctx.compositeCondition()), visitCompositeAction(ctx.compositeAction()));
    }

    @Override
    public ElseStatement visitElseStatement(PokerParser.ElseStatementContext ctx) {
        return new ElseStatement(visitCompositeAction(ctx.compositeAction()));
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
        if (ctx.FOLD() != null) {
            return new ActionNode(ctx.FOLD().getText());
        } else if (ctx.ALLIN() != null) {
            return new ActionNode(ctx.ALLIN().getText());
        } else if (ctx.BET() != null) {
            if (ctx.NUMBER() != null) {
                return new ActionNode(ctx.BET().getText(), Integer.parseInt(ctx.NUMBER().getText()));
            } else {
                // Should never happen or throw an exception if no number is provided
                return new ActionNode(ctx.BET().getText());
            }
        } else if (ctx.CALL() != null) {
            if (ctx.NUMBER() != null && ctx.ANY_() != null) {
                // should never happen or throw an exception
                // throw new Exception("Cannot have both ANY and a number");
                return new ActionNode(ctx.CALL().getText(), Integer.parseInt(ctx.NUMBER().getText())); // For now ignore ANY
            } else if (ctx.NUMBER() != null && ctx.ANY_() == null) {
                return new ActionNode(ctx.CALL().getText(), Integer.parseInt(ctx.NUMBER().getText()));
            } else if (ctx.NUMBER() == null && ctx.ANY_() != null) {
                return new ActionNode(ctx.CALL().getText(), -1); // -1 for ANY
            } else {
                return new ActionNode(ctx.CALL().getText());
            }
        } else if (ctx.USE() != null) {
            if (ctx.strategyName() != null) {
                return new ActionNode(ctx.USE().getText(), ctx.strategyName().getText());
            } else {
                // Should never happen or throw an exception
                return new ActionNode(ctx.USE().getText());
            }
        } else if (ctx.SET() != null) {
            if (ctx.attribute() != null && ctx.NUMBER() != null) {
                return new ActionNode(ctx.SET().getText(), ctx.attribute().getText(), Integer.parseInt(ctx.NUMBER().getText()));
            } else if (ctx.attribute() != null && ctx.exp() != null) {
                return new ActionNode(ctx.SET().getText(), ctx.attribute().getText(), visitExp(ctx.exp()));
            } else {
                return null; // Should never happen or throw an exception
            }
        }

        else {
            return null; // Should never happen or throw an exception
        }
    }

    @Override
    public Expression visitExp(PokerParser.ExpContext ctx) {
        String attributeName = ctx.attribute().getText();
        Expression.ArithmeticOperator operator = switch (ctx.arithOperator().getText()) {
            case "+" -> Expression.ArithmeticOperator.ADD;
            case "-" -> Expression.ArithmeticOperator.SUB;
            case "*" -> Expression.ArithmeticOperator.MUL;
            case "/" -> Expression.ArithmeticOperator.DIV;
            default -> null; // Should never happen or throw an exception
        };
        int value = Integer.parseInt(ctx.NUMBER().getText());
        return new Expression(attributeName, operator, value);
    }

    @Override
    public CreateGame visitCreateGame(PokerParser.CreateGameContext ctx) {
        String gameName = ctx.gameName().getText();
        List<String> playerNames = new ArrayList<>();
        List<Integer> playerBalances = new ArrayList<>();
        PokerParser.GameConfigContext gameConfigContext = ctx.gameConfig();
        PokerParser.PlayersContext playersContext = gameConfigContext.players();
        PokerParser.BalancesContext balancesContext = gameConfigContext.balances();
        for (PokerParser.PlayerNameContext playerContext : playersContext.playerName()) {
            playerNames.add(playerContext.getText());
        }

        for (TerminalNode balanceContext : balancesContext.NUMBER()) {
            playerBalances.add(Integer.parseInt(balanceContext.getText()));
        }

        return new CreateGame(gameName, playerNames, playerBalances);
    }

    @Override
    public UseStrategy visitUseStrategy(PokerParser.UseStrategyContext ctx) {
        String playerName = ctx.playerName().getText();
        String strategyName = ctx.strategyName().getText();
        return new UseStrategy(playerName, strategyName);
    }

    @Override
    public CreateHand visitCreateHand(PokerParser.CreateHandContext ctx) {
        String handName = ctx.handName().getText();
        List<String> playerNames = new ArrayList<>();
        for (PokerParser.PlayerNameContext playerNameContext : ctx.players().playerName()) {
            playerNames.add(playerNameContext.getText());
        }

        List<Integer> playerBalances = new ArrayList<>();
        for (TerminalNode balanceContext : ctx.balances().NUMBER()) {
            playerBalances.add(Integer.parseInt(balanceContext.getText()));
        }

        List<HandConfig> handConfigs = new ArrayList<>();
        if (ctx.handConfig() != null) {
            for (PokerParser.HandConfigContext handConfigContext : ctx.handConfig()) {
                handConfigs.add(visitHandConfig(handConfigContext));
            }
        }

        if (handConfigs.isEmpty()) {
            return new CreateHand(handName, playerNames, playerBalances);
        } else {
            return new CreateHand(handName, playerNames, playerBalances, handConfigs);
        }
    }

    @Override
    public HandConfig visitHandConfig(PokerParser.HandConfigContext ctx) {
        String handConfig = ctx.getText();
        return switch (handConfig) {
            case "HoleCards" -> visitHoleCards(ctx.holeCards());
            case "Flop" -> visitFlop(ctx.flop());
            case "Turn" -> visitTurn(ctx.turn());
            case "River" -> visitRiver(ctx.river());
            case "CommunityCards" -> visitCommunityCards(ctx.communityCards());
            default -> null; // Should never happen or throw an exception
        };
    }

    @Override
    public HoleCards visitHoleCards(PokerParser.HoleCardsContext ctx) {
        List<String> playerNames = new ArrayList<>();
        for (PokerParser.HandContext handContext : ctx.hand()) {
            playerNames.add(handContext.playerName().getText());
        }
        List<List<String>> playerHands = new ArrayList<>();
        for (PokerParser.HandContext handContext : ctx.hand()) {
            List<String> cards = new ArrayList<>();
            for (PokerParser.CardContext card : handContext.cards().card()) {
                cards.add(card.getText());
            }
            playerHands.add(cards);
        }

        Map<String, List<String>> playerHandsMap = Map.ofEntries(
            Map.entry(playerNames.get(0), playerHands.get(0)),
            Map.entry(playerNames.get(1), playerHands.get(1))
        );

        return new HoleCards(playerHandsMap);
    }


    @Override
    public Flop visitFlop(PokerParser.FlopContext ctx) {
        List<String> cards = new ArrayList<>();
        for (PokerParser.CardContext card : ctx.cards().card()) {
            cards.add(card.getText());
        }
        return new Flop(cards);
    }

    @Override
    public Turn visitTurn(PokerParser.TurnContext ctx) {
        String turnCard = ctx.card().getText();
        return new Turn(turnCard);
    }

    @Override
    public River visitRiver(PokerParser.RiverContext ctx) {
        String riverCard = ctx.card().getText();
        return new River(riverCard);
    }

    @Override
    public CommunityCards visitCommunityCards(PokerParser.CommunityCardsContext ctx) {
        List<String> cards = new ArrayList<>();
        for (PokerParser.CardContext card : ctx.cards().card()) {
            cards.add(card.getText());
        }
        return new CommunityCards(cards);
    }

    @Override
    public SimulateHands visitSimulateHands(PokerParser.SimulateHandsContext ctx) {
        String handName = ctx.handName().getText();
        int numHands = Integer.parseInt(ctx.NUMBER().getText());
        return new SimulateHands(handName, numHands);
    }

    @Override
    public SimulateGames visitSimulateGames(PokerParser.SimulateGamesContext ctx) {
        String gameName = ctx.gameName().getText();
        int numGames = Integer.parseInt(ctx.NUMBER().getText());
        List<EndCondition> optionalEndConditions = new ArrayList<>();
        if (ctx.endCondition() != null) {
            for (PokerParser.EndConditionContext endConditionContext : ctx.endCondition()) {
                optionalEndConditions.add(visitEndCondition(endConditionContext));
            }
        }

        if (optionalEndConditions.isEmpty()) {
            return new SimulateGames(gameName, numGames);
        } else {
            return new SimulateGames(gameName, numGames, optionalEndConditions);
        }
    }

    @Override
    public EndCondition visitEndCondition(PokerParser.EndConditionContext ctx) {
//        String endCondition = ctx.getText();
        if (ctx.maxHands() != null) {
            return new EndCondition(ctx.maxHands().getText(), Integer.parseInt(ctx.maxHands().NUMBER().getText()));
        } else if (ctx.remainingPlayers() != null) {
            return new EndCondition(ctx.remainingPlayers().getText(), Integer.parseInt(ctx.remainingPlayers().NUMBER().getText()));
        } else {
            return null; // Should never happen or throw an exception
        }
    }

    @Override
    public Report visitReport(PokerParser.ReportContext ctx) {
        return new Report(ctx.gameName().getText());
    }
}
