package roundmanager;


import libs.*;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import player.IPlayer;
import mock.PlayerMock;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class RoundManagerTest {
    private void compareGameStates(GameState expected, GameState actual, Set<String> excludedFields) {
        if (!excludedFields.contains("players")) {
            Assertions.assertArrayEquals(expected.getPlayers(), actual.getPlayers(), "Players are not equal");
        }
        if (!excludedFields.contains("folded")) {
            Assertions.assertArrayEquals(expected.getFolded(), actual.getFolded(), "Folded arrays are not equal");
        }
        if (!excludedFields.contains("balances")) {
            Assertions.assertArrayEquals(expected.getBalances(), actual.getBalances(), "Balances are not equal");
        }
        if (!excludedFields.contains("pot")) {
            Assertions.assertEquals(expected.getPot(), actual.getPot(), "Pot value is not equal");
        }
        if (!excludedFields.contains("street")) {
            Assertions.assertEquals(expected.getStreet(), actual.getStreet(), "Street is not equal");
        }
        if (!excludedFields.contains("flop")) {
            Assertions.assertArrayEquals(expected.getFlop(), actual.getFlop(), "Flop cards are not equal");
        } else {
            if (expected.getFlop() != null && actual.getFlop() != null) {
                Assertions.assertEquals(expected.getFlop().length, actual.getFlop().length, "Different number of flop cards");
            }
        }
        if (!excludedFields.contains("turn")) {
            Assertions.assertArrayEquals(expected.getTurn(), actual.getTurn(), "Turn card is not equal");
        } else {
            if (expected.getTurn() != null && actual.getTurn() != null) {
                Assertions.assertEquals(expected.getTurn().length, actual.getTurn().length, "Different number of turn cards");
            }
        }
        if (!excludedFields.contains("river")) {
            Assertions.assertArrayEquals(expected.getRiver(), actual.getRiver(), "River cards are not equal");
        } else {
            if (expected.getRiver() != null && actual.getRiver() != null) {
                Assertions.assertEquals(expected.getRiver().length, actual.getRiver().length, "Different number of river cards");
            }
        }
        if (!excludedFields.contains("playerTurn")) {
            Assertions.assertEquals(expected.getPlayerTurn(), actual.getPlayerTurn(), "Player turn is not equal");
        }
        if (!excludedFields.contains("actions")) {
            Assertions.assertArrayEquals(expected.getActions(), actual.getActions(), "Actions are not equal");
        }
        if (!excludedFields.contains("currentBet")) {
            Assertions.assertEquals(expected.getCurrentBet(), actual.getCurrentBet(), "Current bet value is not equal");
        }
    }

    private void compareGameStates(GameState expected, GameState actual) {
        compareGameStates(expected, actual, new HashSet<>());
    }

    private void compareGameStates(GameState expected, GameState actual, String[] excludedFields) {
        compareGameStates(expected, actual, new HashSet<>(List.of(excludedFields)));
    }

    private void compareGameStatesNoCards(GameState expected, GameState actual) {
        Set<String> excludedFields = new HashSet<>(List.of(new String[]{"flop", "turn", "river"}));
        compareGameStates(expected, actual, excludedFields);
    }

    private PlayerMock p1;
    private PlayerMock p2;
    private GameStateBuilder gsBuilder;
    private IRoundManager rm;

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
    void testFold() {
        // Initial game state
        gsBuilder.setPot(10);
        gsBuilder.setBalances(new float[]{100, 200});
        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);

        // Play round
        IRoundManager rm = new RoundManager();
        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

        // Final Game State
        gsBuilder.setStreet(Street.ROUND_OVER);
        gsBuilder.setFolded(new boolean[]{true, false});
        gsBuilder.setBalances(new float[]{100, 210});
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        compareGameStatesNoCards(gsExpected, gsFinal);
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
        gsBuilder.setPlayerTurn(8);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        compareGameStatesNoCards(gsExpected, gsFinal);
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
        gsBuilder.setPlayerTurn(1);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        compareGameStatesNoCards(gsExpected, gsFinal);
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

        compareGameStatesNoCards(gsExpected, gsFinal);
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

        compareGameStatesNoCards(gsExpected, gsFinal);
    }

    @Test
    void testBetCallFold() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        p1.setAction(new Call(20));
        p2.setAction(new Bet(30));
        p3.setAction(new Call(50));

        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3});
        gsBuilder.setBalances(new float[]{100, 200, 300});
        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setBalances(new float[]{100, 170, 270});
        gsBuilder.setFolded(new boolean[]{true, false, false});
        gsBuilder.setStreet(Street.FLOP);
        gsBuilder.setPot(60);
        gsBuilder.setCurrentBet(30);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        compareGameStatesNoCards(gsExpected, gsFinal);
    }

    @Test
    void testBetReraiseFold() {
        p1.pushActions(new Action[]{new Bet(20), new Fold()});
        p2.setAction(new Bet(30));

        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

        gsBuilder.setBalances(new float[]{80, 220});
        gsBuilder.setCurrentBet(30);
        gsBuilder.setPot(50);
        gsBuilder.setFolded(new boolean[]{true, false});
        gsBuilder.setStreet(Street.ROUND_OVER);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        compareGameStatesNoCards(gsExpected, gsFinal);
    }

    @Test
    void testBetReraiseCall() {
        p1.pushActions(new Action[]{new Bet(20), new Call(40)});
        p2.setAction(new Bet(30));

        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

        gsBuilder.setBalances(new float[]{70, 170});
        gsBuilder.setPot(30);
        gsBuilder.setCurrentBet(30);
        gsBuilder.setStreet(Street.FLOP);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        compareGameStatesNoCards(gsExpected, gsFinal);
    }

    @Test
    void testConstantReraise() {
        p1.pushActions(new Action[]{
                new Bet(10),
                new Call(30),
                new Bet(50),
                new Bet(70),
        });
        p2.pushActions(new Action[]{
                new Bet(20),
                new Bet(40),
                new Bet(60),
                new Bet(60),
                new Call(80)
        });

        GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
        GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

        gsBuilder.setBalances(new float[]{30, 130});
        gsBuilder.setPot(140);
        gsBuilder.setCurrentBet(70);
        gsBuilder.setStreet(Street.FLOP);
        GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);

        compareGameStatesNoCards(gsExpected, gsFinal);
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

        compareGameStatesNoCards(gsExpected, gsFinal);
    }

    @Test
    void testStreets() {
        p1.setAction(new Call(10));
        p2.setAction(new Call(10));

        for (Street street : Street.values()) {
            if (street == Street.ROUND_OVER) {
                continue;
            }
            GameState gsInitial = Assertions.assertDoesNotThrow(gsBuilder::build);
            GameState gsFinal = Assertions.assertDoesNotThrow(() -> rm.playRound(gsInitial));

            gsBuilder.setStreet(street.getNext());
            GameState gsExpected = Assertions.assertDoesNotThrow(gsBuilder::build);
            compareGameStatesNoCards(gsExpected, gsFinal);
        }
    }
}