package visitor;

import ast.*;
import ast.PlayerStrategy;
import ast.condition.*;
import ast.strategy.*;

public interface PokerVisitor<T,U> {
    U visit(Program p, T param);
    U visit(CreatePlayer cp, T param);
    U visit(Attribute a, T param);
    U visit(CreateStrategy cs, T param);
    U visit(IfConditional ifConditional, T Param);
    U visit(ElseIfConditional elseIfConditional, T param);
    U visit(ElseStatement elseStatement, T param);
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
