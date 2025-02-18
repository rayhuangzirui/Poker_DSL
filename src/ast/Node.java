package ast;


public abstract class Node {
    abstract public <T, U> U accept(Visitor<T,U> v, T param);
}
