package gamemanager;

import libs.*;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import mock.PlayerMock;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import player.IPlayer;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import static testutils.TestUtils.*;


public class GameManagerTest {
    protected PlayerMock p1;
    protected PlayerMock p2;
    protected GameStateBuilder gsBuilder;


    void testAllInHand(float[] startBalances, float[] endBalances, int[] allInIndex, boolean[] isAllIn, Card[] holeCards, Card[] communityCards) throws InvalidGameStateException, InvalidActionException {
        PlayerMock[] players = new PlayerMock[startBalances.length];
        for (int i = 0; i < startBalances.length; i++) {
            float b = startBalances[i];
            PlayerMock p = new PlayerMock();
            p.setAction(new Call(b));
            players[i] = p;
        }
        for (int i : allInIndex) {
            players[i].pushActions(new Action[]{new AllIn()});
        }

        gsBuilder.setPlayers(players);
        gsBuilder.setBalances(startBalances.clone());
        gsBuilder.setHoleCards(holeCards);
        gsBuilder.setFlop(Arrays.copyOfRange(communityCards, 0,3));
        gsBuilder.setTurn(communityCards[3]);
        gsBuilder.setRiver(communityCards[4]);
        GameState gsInitial = gsBuilder.build();
        GameManager gm =  new GameManager(gsInitial);
        GameState gsFinal = gm.playHand();

        gsBuilder.setStreet(Street.ROUND_OVER);
        float pot = 0;
        for (int i = 0; i < endBalances.length; i++) {
            float bet = startBalances[i] - endBalances[i];
            pot += bet;
        }
        gsBuilder.setPot(pot);
        gsBuilder.setBalances(endBalances);
        gsBuilder.setIsAllIn(isAllIn);
        GameState gsExpected = gsBuilder.build();

        CompareGameStates(gsExpected, gsFinal, new String[]{"currentBet", "pot", "winnerIndex"});
    }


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
    void testSimpleFold() throws InvalidGameStateException, InvalidActionException {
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

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testSimpleShowdown() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Bet(10));
        p2.setAction(new Call(10));
        gsBuilder.setHoleCards(Card.MakeCards("2D 2S AH AC"));
        gsBuilder.setFlop(Card.MakeCards("QD KS JH"));
        gsBuilder.setTurn(new Card("5H"));
        gsBuilder.setRiver(new Card("6C"));
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        GameState gsFinal = gm.playHand();

        gsBuilder.setPot(80);
        gsBuilder.setCurrentBet(10);
        gsBuilder.setBalances(new float[]{60, 240});
        gsBuilder.setFolded(new boolean[]{false, false});
        gsBuilder.setWinnerIndex(1);
        gsBuilder.setStreet(Street.ROUND_OVER);
        GameState gsExpected = gsBuilder.build();

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void test3PlayerShowdown() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Call(30));
        p2.setAction(new Bet(20));
        PlayerMock p3 = new PlayerMock();
        p3.setAction(new Call(20));

        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3});
        gsBuilder.setHoleCards(Card.MakeCards("3S 4C 2D 2S AH AC"));
        gsBuilder.setFlop(Card.MakeCards("QD KS JH"));
        gsBuilder.setTurn(new Card("5H"));
        gsBuilder.setRiver(new Card("6C"));
        gsBuilder.setBalances(new float[]{100, 200, 300});
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        GameState gsFinal = gm.playHand();

        gsBuilder.setPot(240);
        gsBuilder.setCurrentBet(20);
        gsBuilder.setBalances(new float[]{20, 120, 460});
        gsBuilder.setFolded(new boolean[]{false, false, false});
        gsBuilder.setWinnerIndex(2);
        gsBuilder.setStreet(Street.ROUND_OVER);
        GameState gsExpected = gsBuilder.build();

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void test4PlayerFoldShowdown() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        PlayerMock p4 = new PlayerMock();
        p1.pushActions(new Action[] {
                new Bet(10),
                new Bet(20),
                new Bet(30),
                new Bet(10),
                new Call(50)
        });
        p2.pushActions(new Action[] {
                new Call(10),
                new Call(20),
                new Call(20)
        });
        p3.pushActions(new Action[] {
                new Call(10),
                new Call(20),
                new Call(30),
                new Bet(50)
        });
        p4.setAction(new Call(40));


        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3, p4});
        gsBuilder.setHoleCards(Card.MakeCards("AS AD 2S 2D 3C 3H 4H 4S"));
        gsBuilder.setFlop(Card.MakeCards("3D 3S JH"));
        gsBuilder.setTurn(new Card("5H"));
        gsBuilder.setRiver(new Card("6C"));
        gsBuilder.setBalances(new float[]{120, 210, 310, 410});
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        GameState gsFinal = gm.playHand();

        gsBuilder.setPot(310);
        gsBuilder.setCurrentBet(50);
        gsBuilder.setBalances(new float[]{10, 180, 510, 350});
        gsBuilder.setFolded(new boolean[]{false, true, false, true});
        gsBuilder.setWinnerIndex(2);
        gsBuilder.setStreet(Street.ROUND_OVER);
        GameState gsExpected = gsBuilder.build();

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void test4PlayerFoldShowdown2() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        PlayerMock p4 = new PlayerMock();
        p1.pushActions(new Action[] {
                new Bet(10),
                new Bet(20),
                new Bet(30),
                new Bet(40),
        });
        p2.setAction(new Call(20));
        p3.setAction(new Call(30));
        p4.setAction(new Call(40));

        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3, p4});
        gsBuilder.setHoleCards(Card.MakeCards("5S 5D AS AD 3C 3H 4H 4S"));
        gsBuilder.setFlop(Card.MakeCards("AH AC 3S"));
        gsBuilder.setTurn(new Card("KD"));
        gsBuilder.setRiver(new Card("JH"));
        gsBuilder.setBalances(new float[]{100, 200, 300, 400});
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        GameState gsFinal = gm.playHand();

        gsBuilder.setPot(290);
        gsBuilder.setCurrentBet(40);
        gsBuilder.setBalances(new float[]{290, 170, 240, 300});
        gsBuilder.setFolded(new boolean[]{false, true, true, false});
        gsBuilder.setWinnerIndex(0);
        gsBuilder.setStreet(Street.ROUND_OVER);
        GameState gsExpected = gsBuilder.build();

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }


    @Test
    void test4PlayerShowdown() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        PlayerMock p4 = new PlayerMock();
        p1.pushActions(new Action[] {
                new Bet(10),

                new Call(20),
                new Call(20),

                new Call(30),
                new Call(35),

                new Call(40),
                new Call(40),
        });
        p2.pushActions(new Action[] {
                new Call(10),

                new Bet(20),

                new Bet(35),

                new Call(40),
                new Call(40),
        });
        p3.pushActions(new Action[] {
                new Call(10),

                new Call(20),

                new Call(35),

                new Bet(40)
        });
        p4.setAction(new Call(100));


        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3, p4});
        gsBuilder.setHoleCards(Card.MakeCards("AS AD 4C 5C 6H 7H 4H 5H"));
        gsBuilder.setFlop(Card.MakeCards("AH 2H 3H"));
        gsBuilder.setTurn(new Card("KH"));
        gsBuilder.setRiver(new Card("QD"));
        gsBuilder.setBalances(new float[]{105, 205, 305, 405});
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        GameState gsFinal = gm.playHand();

        gsBuilder.setPot(105*4);
        gsBuilder.setCurrentBet(40);
        gsBuilder.setBalances(new float[]{0, 100, 200, 720});
        gsBuilder.setFolded(new boolean[]{false, false, false, false});
        gsBuilder.setWinnerIndex(3);
        gsBuilder.setStreet(Street.ROUND_OVER);
        GameState gsExpected = gsBuilder.build();

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }



    @Test
    void testSimpleGame() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Bet(10));
        p2.setLoopActions(new Action[] {
                new Call(10),
                new Fold()
        });
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        GameState gsFinal = gm.playGame();

        Assertions.assertArrayEquals(new float[]{300, 0}, gsFinal.getBalances());
    }

    @Test
    void test3PlayerGame() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        p1.setAction(new Call(10));
        p2.setLoopActions(new Action[] {
                new Bet(10),
                new Bet(20),
                new Bet(30)
        });
        p3.setAction(new Call(10));

        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3});
        gsBuilder.setBalances(new float[]{200, 200, 1600});
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        GameState gsFinal = gm.playGame();

        Assertions.assertArrayEquals(new float[]{0, 2000, 0}, gsFinal.getBalances());
    }


    @Test
    void testNoEndCondition() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Bet(10));
        p2.setAction(new Call(100));
        gsBuilder.setPlayers(new IPlayer[]{p1, p2});
        gsBuilder.setBalances(new float[]{400, 3000});
        gsBuilder.setHoleCards(Card.MakeCards("2H 7D AC AS"));
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        AtomicReference<GameState> gsFinal = new AtomicReference<>();
        Assertions.assertTimeoutPreemptively(Duration.ofSeconds(3), () -> {
            gsFinal.set(gm.playGame());
        });

        gsBuilder.setBalances(new float[]{0, 3400});
        gsBuilder.setWinnerIndex(1);
        gsBuilder.setStreet(Street.ROUND_OVER);
        GameState gsExpected = gsBuilder.build();

        CompareGameStates(gsExpected, gsFinal.get(), new String[]{
                "pot", "currentBet", "folded", "isAllIn", "flop", "turn", "river", "holeCards"
        });
    }

    @Test
    void testMaxPlayerEndCondition() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        PlayerMock p4 = new PlayerMock();
        p1.setLoopActions(new Action[] {
                new Call(10),
                new Fold()
        });
        p2.setAction(new Bet(10));
        p3.setAction(new Call(10));
        p4.setLoopActions(new Action[] {
                new Call(10),
                new Fold()
        });
        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3, p4});
        gsBuilder.setBalances(new float[]{400, 2000, 2000, 400});
        gsBuilder.setHoleCards(Card.MakeCards("2H 7D AC AS KC KS 2C 7S"));
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        gm.setMaxPlayers(2);
        AtomicReference<GameState> gsFinal = new AtomicReference<>();
        Assertions.assertTimeoutPreemptively(Duration.ofSeconds(3), () -> {
            gsFinal.set(gm.playGame());
        });


        gsBuilder.setStreet(Street.ROUND_OVER);
        GameState gsExpected = gsBuilder.build();

        CompareGameStates(gsExpected, gsFinal.get(), new String[]{
                "pot", "currentBet", "folded", "isAllIn", "flop", "turn", "river", "holeCards", "balances", "street", "winnerIndex"
        });
        float[] balances = gsFinal.get().getBalances();
        Arrays.sort(balances);
        Assertions.assertEquals(0, balances[0]);
        Assertions.assertEquals(0, balances[1]);
        Assertions.assertNotEquals(0, balances[2]);
        Assertions.assertNotEquals(0, balances[3]);
    }

    @Test
    void testMaxHandsEndCondition() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        PlayerMock p4 = new PlayerMock();
        p1.setAction(new Call(10));
        p2.setAction(new Call(10));
        p3.setAction(new Call(10));
        p4.setAction(new Call(10));
        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3, p4});
        gsBuilder.setBalances(new float[]{800, 800, 800, 800});
        gsBuilder.setHoleCards(Card.MakeCards("2H 7D AC AS KC KS 2C 7S"));
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        gm.setMaxHands(30);
        Assertions.assertTimeoutPreemptively(Duration.ofSeconds(3), () -> {
            GameState gsFinal = gm.playGame();
        });
    }

    @Test
    void testBothEndConditions() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        PlayerMock p4 = new PlayerMock();
        p1.setAction(new Bet(10));
        p2.setAction(new Call(10));
        p3.setAction(new Call(10));
        p4.setAction(new Call(10));
        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3, p4});
        gsBuilder.setBalances(new float[]{5000, 5000, 5000, 5000});
        GameState gsInitial = gsBuilder.build();

        GameManager gm = new GameManager(gsInitial);
        gm.setMaxHands(100);
        gm.setMaxPlayers(2);
        Assertions.assertTimeoutPreemptively(Duration.ofSeconds(3), () -> {
            GameState gsFinal = gm.playGame();
        });
    }



    @Test
    void testAllinHand1() throws InvalidGameStateException, InvalidActionException {
        testAllInHand(
                new float[]{100, 100, 100},
                new float[]{0, 0, 300},
                new int[]{1},
                new boolean[]{true, true, true},
                Card.MakeCards("2D 7D 2H 7H AS AC"),
                Card.MakeCards("AD AH 5S 6S 9S 10S")
        );
    }

    @Test
    void testAllinHand2() throws InvalidGameStateException, InvalidActionException {
        testAllInHand(
                new float[]{100, 100, 100},
                new float[]{0, 0, 300},
                new int[]{2},
                new boolean[]{true, true, true},
                Card.MakeCards("2D 7D 2H 7H AS AC"),
                Card.MakeCards("AD AH 5S 6S 9S 10S")
        );
    }
}