package ast.createStrategy;

import ast.Statement;
import visitor.PokerVisitor;

import java.util.List;


public class CreateStrategy extends Statement {
    private final String strategyName;
    private final IfConditional ifConditional;
    private final List<ElseIfConditional> elseIfConditionals;
    private final ElseStatement elseStatement;

    // Constructor with else-if and else statement
    public CreateStrategy(String strategyName, IfConditional ifConditional, List<ElseIfConditional> elseIfConditionals, ElseStatement elseStatement) {
        this.strategyName = strategyName;
        this.ifConditional = ifConditional;
        this.elseIfConditionals = elseIfConditionals;
        this.elseStatement = elseStatement;
    }

    // Constructor with else statement
    public CreateStrategy(String strategyName, IfConditional ifConditional, ElseStatement elseStatement) {
        this.strategyName = strategyName;
        this.ifConditional = ifConditional;
        this.elseIfConditionals = null;
        this.elseStatement = elseStatement;
    }

    // Constructor without else statement
    public CreateStrategy(String strategyName, IfConditional ifConditional, List<ElseIfConditional> elseIfConditionals) {
        this.strategyName = strategyName;
        this.ifConditional = ifConditional;
        this.elseIfConditionals = elseIfConditionals;
        this.elseStatement = null;
    }

    // Constructor without else-if and else statement
    public CreateStrategy(String strategyName, IfConditional ifConditional) {
        this.strategyName = strategyName;
        this.ifConditional = ifConditional;
        this.elseIfConditionals = null;
        this.elseStatement = null;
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
