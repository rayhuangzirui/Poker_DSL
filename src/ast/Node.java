package ast;


import ast.visitor.Visitor;

import java.io.*;

public abstract class Node {
    abstract public <T, U> U accept(Visitor<T,U> v, T param);
}
