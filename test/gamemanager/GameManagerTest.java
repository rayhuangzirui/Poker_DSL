package gamemanager;

import libs.*;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import mock.PlayerMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import player.IPlayer;

import static testutils.TestUtils.*;


public class GameManagerTest {
    protected PlayerMock p1;
    protected PlayerMock p2;
    protected GameStateBuilder gsBuilder;

    @BeforeEach
    public void setUp() {
        p1 = new PlayerMock();
        p2 = new PlayerMock();
        p1.setAction(new Call(10));
        p2.setAction(new Call(10));
        gsBuilder = new GameStateBuilder();
        gsBuilder.setPlayers(new IPlayer[]{p1, p2});
        gsBuilder.setBalances(new float[]{100, 200});
    }

    @Test
    void testSimpleHand() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Bet(10));
        p2.pushActions(new Action[] {
                new Call(10),
                new Call(10),
                new Call(10),
                new Fold()
        });
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        GameState gsFinal = gm.playHand();

        gsBuilder.setPot(70);
        gsBuilder.setCurrentBet(10);
        gsBuilder.setBalances(new float[]{130, 170});
        gsBuilder.setFolded(new boolean[]{false, true});
        gsBuilder.setWinnerIndex(0);
        gsBuilder.setStreet(Street.ROUND_OVER);
        GameState gsExpected = gsBuilder.build();

        CompareGameStatesNoCards(gsExpected, gsFinal);
    }
}