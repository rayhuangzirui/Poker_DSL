package ast.strategy;

import ast.StrategyVisitor;

public class Or extends Logic{
    private final Logic left;
    private final Logic right;

    public Or(Logic left, Logic right) {
        this.left = left;
        this.right = right;
    }

    public Logic getLeft() {
        return left;
    }

    public Logic getRight() {
        return right;
    }

    @Override
    public <T, U> U accept(StrategyVisitor<T, U> v, T param) {
        return v.visit(this, param);
    }
}
