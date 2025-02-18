package ast;

import ast.condition.*;
import ast.strategy.*;

public interface Visitor<T,U> {
    U visit(Program p, T param);

    // strategy visitors
    U visit(PlayerStrategy p, T param);
    U visit(ActionNode p, T param);
    U visit(If p, T param);
    U visit(ElseIf p, T param);
    U visit(Else p, T param);
    U visit(Or p, T param);

    // expression visitors
    U visit(BinaryExpression expr, T param);
    U visit(ValueExpression expr, T param);
    U visit(VariableExpression expr, T param);
}
