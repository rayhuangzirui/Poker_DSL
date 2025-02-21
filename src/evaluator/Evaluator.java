package evaluator;

import ast.Program;

public class Evaluator implements IEvaluator {
    private EvaluatorContext context;

    public Evaluator() {
        this.context = new EvaluatorContext();
    }

    @Override
    public void evaluate(Program program) {
        PokerEvaluatorVisitor visitor = new PokerEvaluatorVisitor();
        program.accept(visitor, context);
    }
}
