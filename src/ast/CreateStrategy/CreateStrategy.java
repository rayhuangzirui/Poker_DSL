package ast.CreateStrategy;

import ast.Statement;
import visitor.PokerVisitor;

import java.util.List;


public class CreateStrategy extends Statement {
    private final String strategyName;
    private final IfConditional ifConditional;
    private final List<ElseIfConditional> elseIfConditionals;
    private final ElseStatement elseStatement;

    public CreateStrategy(String strategyName, IfConditional ifConditional, List<ElseIfConditional> elseIfConditionals, ElseStatement elseStatement) {
        this.strategyName = strategyName;
        this.ifConditional = ifConditional;
        this.elseIfConditionals = elseIfConditionals;
        this.elseStatement = elseStatement;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public IfConditional getIfConditional() {
        return ifConditional;
    }

    public List<ElseIfConditional> getElseIfConditionals() {
        return elseIfConditionals;
    }

    public ElseStatement getElseStatement() {
        return elseStatement;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }

}
