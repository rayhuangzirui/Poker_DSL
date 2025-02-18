package visitor;

import ast.*;
import ast.CreateGame.CreateGame;
import ast.CreateHand.*;
import ast.CreateHand.handConfig.*;
import ast.CreatePlayer.Attribute;
import ast.CreatePlayer.CreatePlayer;
import ast.CreateStrategy.*;
import ast.CreateStrategy.action.Action;
import ast.CreateStrategy.action.CompositeAction;
import ast.CreateStrategy.condition.*;
import ast.Report.Report;
import ast.SimulateGames.EndCondition;
import ast.SimulateGames.SimulateGames;
import ast.SimulateHand.SimulateHands;
import ast.UseStrategy.UseStrategy;

public interface PokerVisitor<T,U> {
    U visit(Program p, T param);
    U visit(CreatePlayer cp, T param);
    U visit(Attribute a, T param);
    U visit(CreateStrategy cs, T param);
    U visit(IfConditional ifConditional, T Param);
    U visit(ElseIfConditional elseIfConditional, T param);
    U visit(ElseStatement elseStatement, T param);
    U visit(Condition c, T param);
    U visit(GT gt, T param);
    U visit(LT lt, T param);
    U visit(GTE gte, T param);
    U visit(LTE lte, T param);
    U visit(EQ eq, T param);
    U visit(NEQ neq, T param);
    U visit(CompositeCondition cc, T param);
    U visit(Action a, T param);
    U visit(CompositeAction ca, T param);
    U visit(CreateGame createGame, T param);
    U visit(Hand hand, T param);
    U visit(HoleCards holeCards, T param);
    U visit(Flop flop, T param);
    U visit(Turn turn, T param);
    U visit(River river, T param);

    U visit(CreateHand createHand, T param);

    U visit(UseStrategy useStrategy, T param);

    U visit(SimulateHands simulateHands, T param);

    U visit(SimulateGames simulateGames, T param);

    U visit(EndCondition endCondition, T param);

    U visit(CommunityCards communityCards, T param);

    U visit(Report report, T t);
    // strategy visitors
//    U visit(PlayerStrategy p, T param);
//    U visit(ActionNode p, T param);
//    U visit(If p, T param);
//    U visit(ElseIf p, T param);
//    U visit(Else p, T param);
//    U visit(Or p, T param);
//
//    // expression visitors
//    U visit(BinaryExpression expr, T param);
//    U visit(ValueExpression expr, T param);
//    U visit(VariableExpression expr, T param);
}
