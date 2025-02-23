package evaluator;

import ast.*;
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
import libs.GameState;
import libs.GameStateBuilder;
import player.IPlayer;
import player.Player;
import reporter.IReporter;
import reporter.Reporter;
import strategy.IStrategy;
import strategy.Strategy;
import visitor.PokerVisitor;

import java.util.List;

public class PokerEvaluatorVisitor implements PokerVisitor<EvaluatorContext, Void> {

    @Override
    public Void visit(Program p, EvaluatorContext ctx) {
        for (Statement stmt : p.getStatements()) {
            stmt.accept(this, ctx);
        }
        return null;
    }

    @Override
    public Void visit(CreatePlayer cp, EvaluatorContext ctx) {
        IPlayer player = new Player(cp);
        ctx.addPlayer(player);
        return null;
    }

    @Override
    public Void visit(Attribute a, EvaluatorContext param) {
        // handle somewhere else
        return null;
    }

    @Override
    public Void visit(CreateGame createGame, EvaluatorContext ctx) {
        // set up the game using game name, player names, and balances (refer to our doc)
        ctx.createGame(createGame.getGameName(), createGame.getPlayerNames(), createGame.getPlayerBalances());
        return null;
    }

    @Override
    public Void visit(HoleCards holeCards, EvaluatorContext ctx) {
        // handle in handconfigvisitor
        return null;
    }

    @Override
    public Void visit(Flop flop, EvaluatorContext ctx) {
        // handle in handconfigvisitor
        return null;
    }

    @Override
    public Void visit(Turn turn, EvaluatorContext ctx) {
        // handle in handconfigvisitor
        return null;
    }

    @Override
    public Void visit(River river, EvaluatorContext ctx) {
        // handle in handconfigvisitor
        return null;
    }

    @Override
    public Void visit(CreateHand createHand, EvaluatorContext ctx) {
        GameStateBuilder builder = new GameStateBuilder();

        // mandatory fields
        List<String> playerNames = createHand.getPlayers();
        List<Integer> balances = createHand.getBalances();
        IPlayer[] gamePlayers = new IPlayer[playerNames.size()];
        float[] gameBalances = new float[balances.size()];
        for (int i = 0; i < playerNames.size(); i++) {
            IPlayer p = ctx.getPlayer(playerNames.get(i));
            if (p == null) {
                throw new RuntimeException("Player " + playerNames.get(i) + " not found for hand " + createHand.getHandName());
            }
            gamePlayers[i] = p;
            gameBalances[i] = balances.get(i);
        }
        builder.setPlayers(gamePlayers);
        builder.setBalances(gameBalances);

        // process optional hand configuration nodes (Hole Cards, Flop, Turn, River, Community Cards)
        List<ast.createHand.handConfig.HandConfig> configs = createHand.getHandConfigs();
        if (configs != null) {
            for (ast.createHand.handConfig.HandConfig config : configs) {
                if (config == null) {
                    continue;
                }
                // delegate processing of each hand config to a helper visitor that updates the builder
                config.accept(new HandConfigVisitor(builder), builder);
            }
        }

        try {
            GameState handState = builder.build();
            ctx.addHandState(createHand.getHandName(), handState);
        } catch (Exception e) {
            throw new RuntimeException("Failed to build hand state: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public Void visit(CreateStrategy cs, EvaluatorContext ctx) {
        IStrategy strategy = new Strategy(cs);
        ctx.addStrategy(cs.getStrategyName(), strategy);
        return null;
    }

    @Override
    public Void visit(IfConditional ifConditional, EvaluatorContext Param) {
        return null;
    }

    @Override
    public Void visit(ElseIfConditional elseIfConditional, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(ElseStatement elseStatement, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(Condition c, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(GT gt, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(LT lt, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(GTE gte, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(LTE lte, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(EQ eq, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(NEQ neq, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(CompositeCondition cc, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(Report report, EvaluatorContext ctx) {
        // generate a report for the game
        IReporter reporter = new Reporter();
        ctx.generateReport(report.getGameName(), reporter);
        return null;
    }

    @Override
    public Void visit(Expression expression, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(SimulateHands simulateHands, EvaluatorContext ctx) {
        ctx.simulateHands(simulateHands.getHandName(), simulateHands.getNumHands());
        return null;
    }
    @Override
    public Void visit(SimulateGames simulateGames, EvaluatorContext ctx) {
        ctx.simulateGames(simulateGames.getGameName(), simulateGames.getNumGames(), simulateGames.getEndConditions());
        return null;
    }

    @Override
    public Void visit(EndCondition endCondition, EvaluatorContext param) {
        return null;
    }

    @Override
    public Void visit(ActionNode a, EvaluatorContext ctx) {
        // process action i.e., fold, bet, call, or use a strategy
        return null;
    }

    @Override
    public Void visit(CompositeAction ca, EvaluatorContext ctx) {
        // process each action in the composite
        for (ActionNode act : ca.getActions()) {
            act.accept(this, ctx);
        }
        return null;
    }

    @Override
    public Void visit(UseStrategy useStrategy, EvaluatorContext ctx) {
        // check if player exists
        IPlayer player = ctx.getPlayer(useStrategy.getPlayerName());
        if (player == null) {
            throw new RuntimeException("Player " + useStrategy.getPlayerName() + " does not exist.");
        }
        // Check if the strategy exists
        IStrategy strategy = ctx.getStrategy(useStrategy.getStrategyName());
        if (strategy == null) {
            throw new RuntimeException("Strategy " + useStrategy.getStrategyName() + " does not exist.");
        }
        // Link them
        player.assignStrategy(strategy);
        return null;
    }

    @Override public Void visit(CommunityCards communityCards, EvaluatorContext ctx) {
        return null;
    }
}
