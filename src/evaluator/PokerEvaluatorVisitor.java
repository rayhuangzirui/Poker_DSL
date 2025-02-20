package evaluator;

import ast.*;
import ast.createGame.CreateGame;
import ast.createHand.CreateHand;
import ast.createPlayer.CreatePlayer;
import ast.createStrategy.CreateStrategy;
import ast.report.Report;
import ast.simulateGames.SimulateGames;
import ast.simulateHand.SimulateHands;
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
        ctx.addPlayer(cp.getName(), cp.getAttributes());
        return null;
    }

    @Override
    public Void visit(CreateGame createGame, EvaluatorContext ctx) {
        // set up the game using game name, player names, and balances (refer to our doc)
        ctx.createGame(createGame.getGameName(), createGame.getPlayerNames(), createGame.getPlayerBalances());
        return null;
    }

    @Override
    public Void visit(CreateHand createHand, EvaluatorContext ctx) {
        // process hand configurations as needed
        // iterate over handConfigs and evaluate each:
        for (HandConfig hc : createHand.getHandConfigs()) {
            hc.accept(this, ctx);
        }
        return null;
    }

    @Override
    public Void visit(CreateStrategy cs, EvaluatorContext ctx) {
        // add the strategy in the runtime context
        ctx.addStrategy(cs.getStrategyName(), cs);
        // eval its conditional branches (if present)
        cs.getIfConditional().accept(this, ctx);
        for (ElseIfConditional eic : cs.getElseIfConditionals()) {
            eic.accept(this, ctx);
        }
        if (cs.getElseStatement() != null) {
            cs.getElseStatement().accept(this, ctx);
        }
        return null;
    }

    @Override
    public Void visit(Report report, EvaluatorContext ctx) {
        // generate a report for the game
        ctx.generateReport(report.getGameName());
        return null;
    }

    @Override
    public Void visit(SimulateGames simulateGames, EvaluatorContext ctx) {
        // execute game sim
        ctx.simulateGames(simulateGames.getGameName(), simulateGames.getNumGames(), simulateGames.getOptionalEndConditions());
        return null;
    }

    @Override
    public Void visit(SimulateHands simulateHands, EvaluatorContext ctx) {
        // hand ism
        ctx.simulateHands(simulateHands.getHandName(), simulateHands.getNumHands());
        return null;
    }

    @Override
    public Void visit(Action a, EvaluatorContext ctx) {
        // process action i.e., fold, bet, call, or use a strategy
        ctx.performAction(a.getActionName(), a.getValue(), a.getCreateStrategy());
        return null;
    }

    @Override
    public Void visit(CompositeAction ca, EvaluatorContext ctx) {
        // process each action in the composite
        for (Action act : ca.getActions()) {
            act.accept(this, ctx);
        }
        return null;
    }

    // TODO
    @Override public Void visit(Attribute a, EvaluatorContext ctx) { return null; }
    @Override public Void visit(IfConditional ic, EvaluatorContext ctx) { return null; }
    @Override public Void visit(ElseIfConditional eic, EvaluatorContext ctx) { return null; }
    @Override public Void visit(ElseStatement es, EvaluatorContext ctx) { return null; }
    @Override public Void visit(Condition c, EvaluatorContext ctx) { return null; }
    @Override public Void visit(GT gt, EvaluatorContext ctx) { return null; }
    @Override public Void visit(LT lt, EvaluatorContext ctx) { return null; }
    @Override public Void visit(GTE gte, EvaluatorContext ctx) { return null; }
    @Override public Void visit(LTE lte, EvaluatorContext ctx) { return null; }
    @Override public Void visit(EQ eq, EvaluatorContext ctx) { return null; }
    @Override public Void visit(NEQ neq, EvaluatorContext ctx) { return null; }
    @Override public Void visit(CompositeCondition cc, EvaluatorContext ctx) { return null; }
    @Override public Void visit(HoleCards holeCards, EvaluatorContext ctx) { return null; }
    @Override public Void visit(Flop flop, EvaluatorContext ctx) { return null; }
    @Override public Void visit(Turn turn, EvaluatorContext ctx) { return null; }
    @Override public Void visit(River river, EvaluatorContext ctx) { return null; }
    @Override public Void visit(UseStrategy useStrategy, EvaluatorContext ctx) { return null; }
    @Override public Void visit(EndCondition endCondition, EvaluatorContext ctx) { return null; }
    @Override public Void visit(CommunityCards communityCards, EvaluatorContext ctx) { return null; }
}
