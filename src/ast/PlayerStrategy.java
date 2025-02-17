package ast;

import ast.visitor.Visitor;

public class PlayerStrategy extends Node{

    @Override
    public <T, U> U accept(Visitor<T, U> v, T param) {
        return v.visit(this, param);
    }
}
