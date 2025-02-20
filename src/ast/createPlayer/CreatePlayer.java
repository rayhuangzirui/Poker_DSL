package ast.createPlayer;

import ast.Statement;
import visitor.PokerVisitor;

import java.util.List;

public class CreatePlayer extends Statement {
    private final String name;
    private final List<Attribute> attributes;

    // Constructor with attributes
    public CreatePlayer(String name, List<Attribute> attributes) {
        this.name = name;
        this.attributes = attributes;
    }

    // Constructor without attributes
    public CreatePlayer(String name) {
        this.name = name;
        this.attributes = null;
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
