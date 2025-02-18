package ast.strategy;

import visitor.Visitor;

import java.util.List;

public class Else extends Logic {
    private final List<Logic> body;

    // body can be null
    public Else(List<Logic> body) {
        this.body = body;
    }

    public List<Logic> getBody() {
        return body;
    }

    @Override
    public <T, U> U accept(Visitor<T, U> v, T param) {
        return v.visit(this, param);
    }
}
