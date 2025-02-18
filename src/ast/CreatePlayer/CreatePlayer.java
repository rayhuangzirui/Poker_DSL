package ast.CreatePlayer;

import ast.Statement;
import visitor.PokerVisitor;

import java.util.List;

public class CreatePlayer extends Statement {
    private final String name;
    private final List<Attribute> attributes;

    public CreatePlayer(String name, List<Attribute> attributes) {
        this.name = name;
        this.attributes = attributes;
    }

    public String getName() {
        return name;
    }

    public List<Attribute> getAttributes() {
        return attributes;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
