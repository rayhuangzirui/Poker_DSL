package strategy;

import ast.PlayerStrategy;
import org.junit.jupiter.api.Test;


public class StrategyTest {
    @Test
    void test1() {
        IStrategy strategy = new Strategy(new PlayerStrategy("strategy1"));
        // TODO
    }
}