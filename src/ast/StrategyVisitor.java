package ast;

import ast.strategy.*;

public interface StrategyVisitor<T,U> {
    U visit(Program p, T param);
    U visit(PlayerStrategy p, T param);
    U visit(ActionNode p, T param);
    U visit(If p, T param);
    U visit(ElseIf p, T param);
    U visit(Else p, T param);
    U visit(Or p, T param);
}
