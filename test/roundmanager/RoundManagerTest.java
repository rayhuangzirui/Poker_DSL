package roundmanager;


import libs.GameState;
import libs.GameStateBuilder;
import libs.Street;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import player.IPlayer;
import player.MockPlayer;


public class RoundManagerTest {
    @Test
    void test1() {
        IPlayer p1 = new MockPlayer();
        IPlayer p2 = new MockPlayer();
        GameStateBuilder builder = new GameStateBuilder();

        // Initial game state
        builder.setPlayers(new IPlayer[]{p1, p2});
        builder.setBalances(new float[]{100, 200});
        GameState gsInitial = Assertions.assertDoesNotThrow(builder::build);

        // Play round
        IRoundManager rm = new RoundManager();
        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial.clone()));

        // Final Game State
        builder.setBalances(new float[]{1, 2});
        builder.setStreet(Street.FLOP);
        builder.setFolded(new boolean[]{true, true});
        GameState gsExpected = Assertions.assertDoesNotThrow(builder::build);

        Assertions.assertEquals(gsExpected, gsFinal);
    }
}