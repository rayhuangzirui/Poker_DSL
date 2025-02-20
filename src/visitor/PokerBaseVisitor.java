package visitor;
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
import ast.createStrategy.condition.*;
import ast.report.Report;
import ast.simulateGames.EndCondition;
import ast.simulateGames.SimulateGames;
import ast.simulateHand.SimulateHands;
import ast.useStrategy.UseStrategy;

public class PokerBaseVisitor<T, U> implements PokerVisitor<T, U> {
    @Override
    public U visit(Program p, T t) {
        return null;
    }

    @Override
    public U visit(CreatePlayer cp, T param) {
        return null;
    }

    @Override
    public U visit(Attribute a, T param) {
        return null;
    }

    @Override
    public U visit(CreateStrategy cs, T param) {
        return null;
    }

    @Override
    public U visit(IfConditional ifConditional, T Param) {
        return null;
    }

    @Override
    public U visit(ElseIfConditional elseIfConditional, T param) {
        return null;
    }

    @Override
    public U visit(ElseStatement elseStatement, T param) {
        return null;
    }

    @Override
    public U visit(Condition c, T param) {
        return null;
    }

    @Override
    public U visit(GT gt, T param) {
        return null;
    }

    @Override
    public U visit(LT lt, T param) {
        return null;
    }

    @Override
    public U visit(GTE gte, T param) {
        return null;
    }

    @Override
    public U visit(LTE lte, T param) {
        return null;
    }

    @Override
    public U visit(EQ eq, T param) {
        return null;
    }

    @Override
    public U visit(NEQ neq, T param) {
        return null;
    }

    @Override
    public U visit(CompositeCondition cc, T param) {
        return null;
    }

    @Override
    public U visit(ActionNode a, T param) {
        return null;
    }

    @Override
    public U visit(CompositeAction ca, T param) {
        return null;
    }

    @Override
    public U visit(CreateGame createGame, T param) {
        return null;
    }

    @Override
    public U visit(Hand hand, T param) {
        return null;
    }

    @Override
    public U visit(HoleCards holeCards, T param) {
        return null;
    }

    @Override
    public U visit(Flop flop, T param) {
        return null;
    }

    @Override
    public U visit(Turn turn, T param) {
        return null;
    }

    @Override
    public U visit(River river, T param) {
        return null;
    }

    @Override
    public U visit(CreateHand createHand, T param) {
        return null;
    }

    @Override
    public U visit(UseStrategy useStrategy, T param) {
        return null;
    }

    @Override
    public U visit(SimulateHands simulateHands, T param) {
        return null;
    }

    @Override
    public U visit(SimulateGames simulateGames, T param) {
        return null;
    }

    @Override
    public U visit(EndCondition endCondition, T param) {
        return null;
    }

    @Override
    public U visit(CommunityCards communityCards, T param) {
        return null;
    }

    @Override
    public U visit(Report report, T t) {
        return null;
    }
}
