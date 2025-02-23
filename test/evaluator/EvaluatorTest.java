package evaluator;


import org.junit.jupiter.api.BeforeEach;

public class EvaluatorTest {
    private IEvaluator evaluator;
    private EvaluatorContext ctx;

    @BeforeEach
    void setUp() {
        evaluator = new Evaluator();
        ctx = new EvaluatorContext();
    }
}