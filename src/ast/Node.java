package ast;


import visitor.PokerVisitor;

public abstract class Node {
    abstract public <T, U> U accept(PokerVisitor<T,U> v, T param);
}
