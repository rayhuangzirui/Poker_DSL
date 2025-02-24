package roundmanager;


import gamemanager.GameManager;
import libs.*;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import player.IPlayer;
import mock.PlayerMock;
import static testutils.TestUtils.*;

import java.util.Arrays;


public class RoundManagerTest {

    protected PlayerMock p1;
    protected PlayerMock p2;
    protected GameStateBuilder gsBuilder;
    protected RoundManager rm;

    void testAllInRound(float[] startBalances, float[] endBalances, int[] allInIndex, boolean[] isAllIn) throws InvalidGameStateException, InvalidActionException {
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
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setStreet(Street.FLOP);
        float pot = 0;
        float maxBet = 0;
        for (int i = 0; i < endBalances.length; i++) {
            float bet = startBalances[i] - endBalances[i];
            maxBet = Math.max(maxBet, bet);
            pot += bet;
        }
        gsBuilder.setPot(pot);
        gsBuilder.setCurrentBet(maxBet);
        gsBuilder.setBalances(endBalances);
        gsBuilder.setIsAllIn(isAllIn);
        GameState gsExpected = gsBuilder.build();

        CompareGameStatesNoCards(gsExpected, gsFinal);
    }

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
        p1.setAction(new Fold());
        p2.setAction(new Fold());
        gsBuilder = new GameStateBuilder();
        gsBuilder.setPlayers(new IPlayer[]{p1, p2});
        gsBuilder.setBalances(new float[]{100, 200});
        rm = new RoundManager();
    }

    @Test
    void testFold() throws InvalidGameStateException, InvalidActionException {
        // Initial game state
        gsBuilder.setPot(10);
        gsBuilder.setBalances(new float[]{100, 200});
        GameState gsInitial = gsBuilder.build();

        // Play round
        IRoundManager rm = new RoundManager();
        GameState gsFinal = rm.playRound(gsInitial);

        // Final Game State
        gsBuilder.setStreet(Street.ROUND_OVER);
        gsBuilder.setFolded(new boolean[]{true, false});
        gsBuilder.setBalances(new float[]{100, 210});
        gsBuilder.setWinnerIndex(1);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testFoldManyPlayers() {
        int potSize = 13;
        int nPlayers = 10;
        PlayerMock[] players = new PlayerMock[nPlayers];
        for (int i = 0; i < nPlayers; i++) {
            PlayerMock p = new PlayerMock();
            p.setAction(new Fold());
            players[i] = p;
        }
        float[] balances = new float[nPlayers];
        Arrays.fill(balances, 100);

        gsBuilder.setPlayers(players);
        gsBuilder.setBalances(balances);
        gsBuilder.setPot(potSize);
        gsBuilder.setStreet(Street.PRE_FLOP);
        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);

        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

        gsBuilder.setStreet(Street.ROUND_OVER);
        boolean[] foldedExpected = new boolean[nPlayers];
        Arrays.fill(foldedExpected, true);
        foldedExpected[nPlayers - 1] = false;
        float[] expectedBalances = balances.clone();
        expectedBalances[nPlayers - 1] = 100 + potSize;
        gsBuilder.setFolded(foldedExpected);
        gsBuilder.setBalances(expectedBalances);
        gsBuilder.setWinnerIndex(nPlayers - 1);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testSimpleBetFold() {
        p1.setAction(new Bet(30));
        p2.setAction(new Fold());

        gsBuilder.setPlayers(new IPlayer[]{p1, p2});
        gsBuilder.setBalances(new float[]{100, 200});
        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

        gsBuilder.setStreet(Street.ROUND_OVER);
        gsBuilder.setPot(30);
        gsBuilder.setCurrentBet(30);
        gsBuilder.setBalances(new float[]{100, 200});
        gsBuilder.setFolded(new boolean[]{false, true});
        gsBuilder.setWinnerIndex(0);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testSimpleBetCall() {
        p1.setAction(new Bet(30));
        p2.setAction(new Call(30));

        gsBuilder.setBalances(new float[]{100, 200});
        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

        gsBuilder.setBalances(new float[]{70, 170});
        gsBuilder.setStreet(Street.FLOP);
        gsBuilder.setPot(60);
        gsBuilder.setCurrentBet(30);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testBetCall3Players() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        p1.setAction(new Call(30));
        p2.setAction(new Bet(30));
        p3.setAction(new Call(50));

        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3});
        gsBuilder.setBalances(new float[]{100, 200, 300});
        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setBalances(new float[]{70, 170, 270});
        gsBuilder.setStreet(Street.FLOP);
        gsBuilder.setPot(90);
        gsBuilder.setCurrentBet(30);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testBetCallFold() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        p1.setAction(new Call(20));
        p2.setAction(new Bet(30));
        p3.setAction(new Call(50));

        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3});
        gsBuilder.setBalances(new float[]{100, 200, 300});
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setBalances(new float[]{100, 170, 270});
        gsBuilder.setFolded(new boolean[]{true, false, false});
        gsBuilder.setStreet(Street.FLOP);
        gsBuilder.setPot(60);
        gsBuilder.setCurrentBet(30);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testBetReraiseFold() throws InvalidGameStateException, InvalidActionException {
        p1.pushActions(new Action[]{new Bet(20), new Fold()});
        p2.setAction(new Bet(30));

        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setBalances(new float[]{80, 220});
        gsBuilder.setCurrentBet(30);
        gsBuilder.setPot(50);
        gsBuilder.setFolded(new boolean[]{true, false});
        gsBuilder.setStreet(Street.ROUND_OVER);
        gsBuilder.setWinnerIndex(1);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testBetReraiseCall() {
        p1.pushActions(new Action[]{new Bet(20), new Call(40)});
        p2.setAction(new Bet(30));

        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

        gsBuilder.setBalances(new float[]{70, 170});
        gsBuilder.setPot(60);
        gsBuilder.setCurrentBet(30);
        gsBuilder.setStreet(Street.FLOP);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testConstantReraise() throws InvalidGameStateException, InvalidActionException {
        p1.pushActions(new Action[]{
                new Bet(10),
                new Bet(30),
                new Bet(50),
                new Bet(70),
        });
        p2.pushActions(new Action[]{
                new Bet(20),
                new Bet(40),
                new Bet(60),
                new Call(80)
        });

        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setBalances(new float[]{30, 130});
        gsBuilder.setPot(140);
        gsBuilder.setCurrentBet(70);
        gsBuilder.setStreet(Street.FLOP);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void test3PlayerReraise() {
        PlayerMock p3 = new PlayerMock();
        p1.pushActions(new Action[]{
                new Call(10),
                new Bet(30),
                new Bet(50),
                new Call(70),
                new Call(70),
        });
        p2.pushActions(new Action[]{
                new Bet(10),
                new Call(40),
                new Call(50),
                new Bet(70),
                new Bet(100), //This action shouldn't happen
        });
        p3.pushActions(new Action[]{
                new Call(10),
                new Bet(40),
                new Bet(60),
                new Call(70),
        });

        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3});
        gsBuilder.setBalances(new float[]{100, 200, 300});
        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

        gsBuilder.setBalances(new float[]{30, 130, 230});
        gsBuilder.setPot(210);
        gsBuilder.setCurrentBet(70);
        gsBuilder.setStreet(Street.FLOP);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        CompareGameStatesNoCardsNoAllIn(gsExpected, gsFinal);
    }

    @Test
    void testStreets() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Call(10));
        p2.setAction(new Call(10));

        GameState gs = gsBuilder.build();
        for (Street street : Street.values()) {
            if (street == Street.ROUND_OVER) {
                continue;
            }
            gs = rm.playRound(gs);

            gsBuilder.setStreet(street.getNext());
            GameState gsExpected = gsBuilder.build();
            CompareGameStates(gsExpected, gs, new String[]{"flop", "turn", "river", "holeCards", "winnerIndex"});
        }
    }

    @Test
    void testDealCommunityAllRandom() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Call(10));
        p2.setAction(new Call(10));
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);
        Card[] flop = gsFinal.getFlop();
        Assertions.assertEquals(3, flop.length);
        for (Card c : flop ) {
            Assertions.assertNotNull(c);
        }
    }

    @Test
    void testDealCommunityPartialRandom() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Call(10));
        p2.setAction(new Call(10));
        Card myCard = new Card("AH");
        gsBuilder.setFlop(new Card[]{
                null,
                null,
                myCard
        });
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);
        Card[] flop = gsFinal.getFlop();
        Assertions.assertEquals(3, flop.length);
        for (Card c : flop ) {
            Assertions.assertNotNull(c);
        }
        Assertions.assertEquals(myCard, flop[2]);
    }

    @Test
    void testTurnRandom() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Call(10));
        p2.setAction(new Call(10));
        gsBuilder.setStreet(Street.FLOP);
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);
        Assertions.assertNotNull(gsFinal.getTurn());
    }

    @Test
    void testRiverFixed() throws InvalidGameStateException, InvalidActionException {
        Card myCard = new Card("KH");
        gsBuilder.setStreet(Street.TURN);
        gsBuilder.setRiver(myCard);
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);
        Assertions.assertEquals(myCard, gsFinal.getRiver());
    }

    @Test
    void testHoleCardsAllRandom() throws InvalidGameStateException, InvalidActionException {
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);
        Card[] holeCards = gsFinal.getHoleCards();
        Assertions.assertEquals(4, holeCards.length);
        for (Card c : holeCards ) {
            Assertions.assertNotNull(c);
        }
    }

    @Test
    void testHoleCardsPartialRandom() throws InvalidGameStateException, InvalidActionException {
        Card myCard1 = new Card("2D");
        Card myCard2 = new Card("7S");
        gsBuilder.setHoleCards(new Card[]{
                myCard1,
                null,
                null,
                myCard2
        });
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);
        Card[] holeCards = gsFinal.getHoleCards();
        Assertions.assertEquals(4, holeCards.length);
        for (Card c : holeCards ) {
            Assertions.assertNotNull(c);
        }
        Assertions.assertEquals(myCard1, holeCards[0]);
        Assertions.assertEquals(myCard2, holeCards[3]);
    }

    @Test
    void testSimpleAllIn() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new AllIn());
        p2.setAction(new Call(100));

        gsBuilder.setPlayers(new IPlayer[]{p1, p2});
        gsBuilder.setBalances(new float[]{100, 200});
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setStreet(Street.FLOP);
        gsBuilder.setPot(200);
        gsBuilder.setCurrentBet(100);
        gsBuilder.setBalances(new float[]{0, 100});
        gsBuilder.setFolded(new boolean[]{false, false});
        gsBuilder.setIsAllIn(new  boolean[]{true, false});
        GameState gsExpected = gsBuilder.build();

        CompareGameStatesNoCards(gsExpected, gsFinal);
    }

    @Test
    void test3PlayerAllIn() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        p1.setAction(new AllIn());
        p2.setAction(new Call(100));
        p3.setAction(new Call(100));

        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3});
        gsBuilder.setBalances(new float[]{100, 200, 300});
        GameState gsInitial = gsBuilder.build();
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setStreet(Street.FLOP);
        gsBuilder.setPot(300);
        gsBuilder.setCurrentBet(100);
        gsBuilder.setBalances(new float[]{0, 100, 200});
        gsBuilder.setFolded(new boolean[]{false, false, false});
        gsBuilder.setIsAllIn(new  boolean[]{true, false, false});
        GameState gsExpected = gsBuilder.build();

        CompareGameStatesNoCards(gsExpected, gsFinal);
    }

    @Test
    void testAllInReopenAction() throws InvalidGameStateException, InvalidActionException {
        testAllInRound(
                new float[]{200, 100, 300},
                new float[]{100, 0, 200},
                new int[]{1},
                new boolean[]{false, true, false}
        );
    }

    @Test
    void testMultiAllIn() throws InvalidGameStateException, InvalidActionException {
        testAllInRound(
                new float[]{300, 200, 100, 200, 300},
                new float[]{100, 0, 0, 0, 100},
                new int[]{1, 2},
                new boolean[]{false, true, true, true, false}
        );
    }

    @Test
    void testMultiAllIn2() throws InvalidGameStateException, InvalidActionException {
        testAllInRound(
                new float[]{500, 100, 500, 200, 500},
                new float[]{300, 0, 300, 0, 300},
                new int[]{1, 3},
                new boolean[]{false, true, false, true, false}
        );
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
}