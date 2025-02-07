package player;

import ast.PlayerStrategy;
import org.junit.jupiter.api.Test;
import strategy.IStrategy;
import strategy.Strategy;


public class PlayerTest {
    @Test
    void canAssignStrategy() {
        Player ps = new Player();
        Strategy st = new Strategy(new PlayerStrategy("strategy1"));
        ps.assignStrategy(st);
        assert ps.strategy == st;
    }
}