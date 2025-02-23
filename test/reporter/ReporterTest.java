package reporter;

import libs.GameState;
import libs.GameStateBuilder;
import libs.Street;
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
    void testNullGameCase() {
        String result = reporter.reportSimulateGame(null, null);
        assertEquals("No simulated game results to report", result);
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
        assertTrue(result.contains("0.7"));
        assertTrue(result.contains("0.3"));
    }

    @Test
    void testAverageGains() throws InvalidGameStateException {
        GameState[] states = new GameState[10];
        gsb.setPlayers(new PlayerMock[]{p1, p2});
        gsb.setBalances(new float[]{1000, 1000});
        GameState initialGameState = gsb.build();

        // set states s.t. P1 gains 100 each game, P2 loses 100 each game
        for (int i = 0; i < 10; i++) {
            gsb.setBalances(new float[]{1100, 900});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        String result = reporter.reportSimulateGame(initialGameState, states);

        assertTrue(result.contains("Average gain/loss:"));
        assertTrue(result.contains("100.0"));
        assertTrue(result.contains("-100.0"));
    }


    @Test
    void testFoldRates() throws InvalidGameStateException {
        GameState[] states = new GameState[10];
        gsb.setPlayers(new PlayerMock[]{p1, p2});

        // Set up initial state
        gsb.setBalances(new float[]{1000, 1000});
        gsb.setFolded(new boolean[]{false, false});
        GameState initialGameState = gsb.build();

        // P1 folds 8 times, P2 folds 2 times
        for (int i = 0; i < 8; i++) {
            gsb.setFolded(new boolean[]{true, false});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }
        for (int i = 8; i < 10; i++) {
            gsb.setFolded(new boolean[]{false, true});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        String result = reporter.reportSimulateGame(initialGameState, states);

        assertTrue(result.contains("Fold rate:"));
        assertTrue(result.contains("0.8"));
        assertTrue(result.contains("0.2"));
    }

    @Test
    void testShowdownRates() throws InvalidGameStateException {
        GameState[] states = new GameState[10];

        gsb.setPlayers(new PlayerMock[]{p1, p2});
        gsb.setBalances(new float[]{1000, 1000});
        gsb.setFolded(new boolean[]{false, false});
        GameState initialGameState = gsb.build();

        // 6 games reach showdown, neither player folding
        for (int i = 0; i < 6; i++) {
            gsb.setStreet(Street.SHOWDOWN);
            gsb.setFolded(new boolean[]{false, false});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        // 4 games, with P1 folding
        for (int i = 6; i < 10; i++) {
            gsb.setStreet(Street.FLOP);
            gsb.setFolded(new boolean[]{true, false});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        String result = reporter.reportSimulateGame(initialGameState, states);

        assertTrue(result.contains("Showdown rate:"));
        assertTrue(result.contains("PlayerMock: 0.6"));
        assertTrue(result.contains("PlayerMock: 0.6"));
    }

    @Test
    void testMixedGameStates() throws InvalidGameStateException {
        GameState[] states = new GameState[4];
        gsb.setPlayers(new PlayerMock[]{p1, p2});
        gsb.setBalances(new float[]{100, 100}); // Initial balance for all games
        GameState initialGameState = gsb.build();

        // Game 1: P1 wins at showdown
        gsb.setStreet(Street.ROUND_OVER);
        gsb.setFolded(new boolean[]{false, false});
        gsb.setBalances(new float[]{150, 50});
        states[0] = gsb.build();

        // Game 2: P2 wins, P1 folds
        gsb.setStreet(Street.ROUND_OVER);
        gsb.setFolded(new boolean[]{true, false});
        gsb.setBalances(new float[]{70, 130});
        states[1] = gsb.build();

        // Game 3: P1 wins, P2 folds
        gsb.setStreet(Street.ROUND_OVER);
        gsb.setFolded(new boolean[]{false, true});
        gsb.setBalances(new float[]{140, 60});
        states[2] = gsb.build();

        // Game 4: P2 wins at showdown
        gsb.setStreet(Street.ROUND_OVER);
        gsb.setFolded(new boolean[]{false, false});
        gsb.setBalances(new float[]{40, 160});
        states[3] = gsb.build();

        String result = reporter.reportSimulateGame(initialGameState, states);

        // win rates
        assertTrue(result.contains("Win rate:"));
        assertTrue(result.contains("PlayerMock: 0.5"));
        assertTrue(result.contains("PlayerMock: 0.5"));

        // average gains/losses
        // P1: (+50-30+40-60)/4 = 0
        // P2: (-50+30-40+60)/4 = 0
        assertTrue(result.contains("Average gain/loss:"));
        assertTrue(result.contains("PlayerMock: 0.0"));
        assertTrue(result.contains("PlayerMock: 0.0"));

        // fold rates
        assertTrue(result.contains("Fold rate:"));
        assertTrue(result.contains("PlayerMock: 0.25"));
        assertTrue(result.contains("PlayerMock: 0.25"));

        // showdown rates
        assertTrue(result.contains("Showdown rate:"));
        assertTrue(result.contains("PlayerMock: 0.5"));
        assertTrue(result.contains("PlayerMock: 0.5"));
    }

    @Test
    void testFivePlayerGame() throws InvalidGameStateException {
        // create 3 extra players
        PlayerMock p3 = new PlayerMock();
        PlayerMock p4 = new PlayerMock();
        PlayerMock p5 = new PlayerMock();

        GameState[] states = new GameState[10];
        gsb.setPlayers(new PlayerMock[]{p1, p2, p3, p4, p5});
        gsb.setBalances(new float[]{100, 100, 100, 100, 100});
        GameState initialGameState = gsb.build();

        // 2 games: P1 wins showdown, others don't fold s
        for (int i = 0; i < 2; i++) {
            gsb.setStreet(Street.ROUND_OVER);
            gsb.setFolded(new boolean[]{false, false, false, false, false});
            gsb.setBalances(new float[]{300, 50, 50, 50, 50});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        // 2 games: P2 wins, P4 and P5 fold, others show down
        for (int i = 2; i < 4; i++) {
            gsb.setStreet(Street.ROUND_OVER);
            gsb.setFolded(new boolean[]{false, false, false, true, true});
            gsb.setBalances(new float[]{50, 250, 50, 75, 75}); // P2 wins
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        // 2 games: P3 wins, other folds
        for (int i = 4; i < 6; i++) {
            gsb.setStreet(Street.ROUND_OVER);
            gsb.setFolded(new boolean[]{true, true, false, true, true});
            gsb.setBalances(new float[]{75, 75, 200, 75, 75});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        // 2 games: P4 wins showdown, others fold except P5
        for (int i = 6; i < 8; i++) {
            gsb.setStreet(Street.ROUND_OVER);
            gsb.setFolded(new boolean[]{true, true, true, false, false});
            gsb.setBalances(new float[]{75, 75, 75, 225, 50});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        // Last 2 games: P5 wins, everyone folds
        for (int i = 8; i < 10; i++) {
            gsb.setStreet(Street.ROUND_OVER);
            gsb.setFolded(new boolean[]{true, true, true, true, false});
            gsb.setBalances(new float[]{80, 80, 80, 80, 180});
            try {
                states[i] = gsb.build();
            } catch (InvalidGameStateException e) {
                fail("InvalidGameStateException is thrown");
            }
        }

        String result = reporter.reportSimulateGame(initialGameState, states);

        // average gains/losses
        // P1: (+50-30+40-60)/4 = 0
        // P2: (-50+30-40+60)/4 = 0
        assertTrue(result.contains("Average gain/loss:"));
        assertTrue(result.contains("PlayerMock: 16.0"));
        assertTrue(result.contains("PlayerMock: 6.0"));
        assertTrue(result.contains("PlayerMock: -9.0"));
        assertTrue(result.contains("PlayerMock: 1.0"));
        assertTrue(result.contains("PlayerMock: -14.0"));

        // win rates
        assertTrue(result.contains("Win rate:"));
        assertTrue(result.contains("PlayerMock: 0.2"));
        assertTrue(result.contains("PlayerMock: 0.2"));
        assertTrue(result.contains("PlayerMock: 0.2"));
        assertTrue(result.contains("PlayerMock: 0.2"));
        assertTrue(result.contains("PlayerMock: 0.2"));

        // fold rates
        assertTrue(result.contains("Fold rate:"));
        assertTrue(result.contains("PlayerMock: 0.4"));
        assertTrue(result.contains("PlayerMock: 0.4"));
        assertTrue(result.contains("PlayerMock: 0.2"));
        assertTrue(result.contains("PlayerMock: 0.6"));
        assertTrue(result.contains("PlayerMock: 0.4"));

        // showdown rates
        assertTrue(result.contains("Showdown rate:"));
        assertTrue(result.contains("PlayerMock: 0.4"));
        assertTrue(result.contains("PlayerMock: 0.2"));
        assertTrue(result.contains("PlayerMock: 0.4"));
        assertTrue(result.contains("PlayerMock: 0.2"));
        assertTrue(result.contains("PlayerMock: 0.2"));
    }
}