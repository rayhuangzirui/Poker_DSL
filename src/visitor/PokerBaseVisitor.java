package visitor;
import ast.*;
import ast.CreateGame.CreateGame;
import ast.CreateHand.CreateHand;
import ast.CreateHand.handConfig.*;
import ast.CreatePlayer.Attribute;
import ast.CreatePlayer.CreatePlayer;
import ast.CreateStrategy.CreateStrategy;
import ast.CreateStrategy.ElseIfConditional;
import ast.CreateStrategy.ElseStatement;
import ast.CreateStrategy.IfConditional;
import ast.CreateStrategy.action.Action;
import ast.CreateStrategy.action.CompositeAction;
import ast.CreateStrategy.condition.*;
import ast.Report.Report;
import ast.SimulateGames.EndCondition;
import ast.SimulateGames.SimulateGames;
import ast.SimulateHand.SimulateHands;
import ast.UseStrategy.UseStrategy;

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
    public U visit(Action a, T param) {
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
