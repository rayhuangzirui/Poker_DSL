package ast.strategy;

import ast.StrategyVisitor;
import ast.condition.Expression;

import java.util.List;

public class If extends Logic {
    private final Expression condition;
    private final List<Logic> body;
    private final List<ElseIf> elseIfBlocks;
    private final Else elseBlock;

    // body, elseIfBlocks, elseBlock can be null
    public If(Expression condition, List<Logic> body, List<ElseIf> elseIfBlocks, Else elseBlock) {
        this.condition = condition;
        this.body = body;
        this.elseIfBlocks = elseIfBlocks;
        this.elseBlock = elseBlock;
    }

    public Expression getCondition() {
        return condition;
    }

    public List<Logic> getBody() {
        return body;
    }

    public List<ElseIf> getElseIfBlocks() {
        return elseIfBlocks;
    }

    public Else getElseBlock() {
        return elseBlock;
    }

    @Override
    public <T, U> U accept(StrategyVisitor<T, U> v, T param) {
        return v.visit(this, param);
    }
}
