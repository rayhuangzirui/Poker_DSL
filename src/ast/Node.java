package ast;


public abstract class Node {
    abstract public <T, U> U accept(StrategyVisitor<T,U> v, T param);
}
