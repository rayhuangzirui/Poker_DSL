package reporter;

import libs.GameState;
import libs.GameStateBuilder;
import libs.exceptions.InvalidGameStateException;
import mock.PlayerMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class ReporterTest {
    private IReporter reporter;
    private PlayerMock p1;
    private PlayerMock p2;
    private GameStateBuilder gsb;

    @BeforeEach
    void setup() {
        reporter = new Reporter();
        gsb = new GameStateBuilder();
        p1 = new PlayerMock();
        p2 = new PlayerMock();
    }

    @Test
    void testNullCase() {
        String result = reporter.reportSimulateHand(null, null);
        assertEquals("No simulated hand results to report", result);
    }

    @Test
    void testEmptyCase() {
        String result = reporter.reportSimulateHand(new GameState(), new GameState[0]);
        assertEquals("No simulated hand results to report", result);
    }

    @Test
    void testWinRates() throws InvalidGameStateException  {
        GameState[] states = new GameState[10];

        gsb.setPlayers(new PlayerMock[]{p1, p2});

        gsb.setBalances(new float[]{100, 100});
        GameState initialGameState;
        initialGameState = gsb.build();

        // player 1 win 7 games
        for (int i = 0; i < 7; i++) {
            gsb.setBalances(new float[]{200, 0});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        // player 2 win 3 games
        for (int i = 7; i < 10; i++) {
            gsb.setBalances(new float[]{0, 200});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        String result = reporter.reportSimulateGame(initialGameState, states);

        assertTrue(result.contains("Win rate:"));
        assertTrue(result.contains("Player 1: 0.7"));
        assertTrue(result.contains("Player 2: 0.3"));
    }

}