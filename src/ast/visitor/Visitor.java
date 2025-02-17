package ast.visitor;

import ast.*;

public interface Visitor<T,U> {
    U visit(Program p, T param);
    U visit(PlayerStrategy p, T param);
}
