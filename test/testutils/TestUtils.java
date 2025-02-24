package testutils;

import libs.*;
import org.junit.jupiter.api.Assertions;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TestUtils {
    public static void CompareGameStates(GameState expected, GameState actual, Set<String> excludedFields) {
        if (!excludedFields.contains("players")) {
            Assertions.assertArrayEquals(expected.getPlayers(), actual.getPlayers(), "Players are not equal");
        }
        if (!excludedFields.contains("maxWinnings")) {
            Assertions.assertArrayEquals(expected.getMaxWinnings(), actual.getMaxWinnings(),  "Max winnings are not equal");
        }
        if (!excludedFields.contains("folded")) {
            Assertions.assertArrayEquals(expected.getFolded(), actual.getFolded(), "Folded arrays are not equal");
        }
        if (!excludedFields.contains("isAllIn")) {
            Assertions.assertArrayEquals(expected.getIsAllIn(), actual.getIsAllIn(), "All in arrays are not equal");
        }
        if (!excludedFields.contains("balances")) {
            Assertions.assertArrayEquals(expected.getBalances(), actual.getBalances(), "Balances are not equal");
        }
        if (!excludedFields.contains("holeCards")) {
            Assertions.assertArrayEquals(expected.getHoleCards(), actual.getHoleCards(), "Hole cards are not equal");
        }
        if (!excludedFields.contains("SB")) {
            Assertions.assertEquals(expected.getSB(), actual.getSB(), "SB is not equal");
        }
        if (!excludedFields.contains("BB")) {
            Assertions.assertEquals(expected.getBB(), actual.getBB(), "BB is not equal");
        }
        if (!excludedFields.contains("flop")) {
            Assertions.assertArrayEquals(expected.getFlop(), actual.getFlop(), "Flop cards are not equal");
        } else {
            if (expected.getFlop() != null && actual.getFlop() != null) {
                Assertions.assertEquals(expected.getFlop().length, actual.getFlop().length, "Different number of flop cards");
            }
        }
        if (!excludedFields.contains("turn")) {
            Assertions.assertEquals(expected.getTurn(), actual.getTurn(), "Turn card is not equal");
        }
        if (!excludedFields.contains("river")) {
            Assertions.assertEquals(expected.getRiver(), actual.getRiver(), "River cards are not equal");
        }
        if (!excludedFields.contains("pot")) {
            Assertions.assertEquals(expected.getPot(), actual.getPot(), "Pot value is not equal");
        }
        if (!excludedFields.contains("currentBet")) {
            Assertions.assertEquals(expected.getCurrentBet(), actual.getCurrentBet(), "Current bet value is not equal");
        }
        if (!excludedFields.contains("street")) {
            Assertions.assertEquals(expected.getStreet(), actual.getStreet(), "Street is not equal");
        }
        if (!excludedFields.contains("winnerIndex")) {
            Assertions.assertEquals(expected.getWinnerIndex(), actual.getWinnerIndex(), "Winner index is not equal");
        }
        if (!excludedFields.contains("actions")) {
            Assertions.assertArrayEquals(expected.getActions(), actual.getActions(), "Actions are not equal");
        }
    }

    public static void CompareGameStates(GameState expected, GameState actual) {
        CompareGameStates(expected, actual, new HashSet<>());
    }

    public static void CompareGameStates(GameState expected, GameState actual, String[] excludedFields) {
        CompareGameStates(expected, actual, new HashSet<>(List.of(excludedFields)));
    }

    public static void CompareGameStatesNoCardsNoAllIn(GameState expected, GameState actual) {
        Set<String> excludedFields = new HashSet<>(List.of(new String[]{"flop", "turn", "river", "holeCards", "maxWinnings", "isAllIn"}));
        CompareGameStates(expected, actual, excludedFields);
    }

    public static void CompareGameStatesNoCards(GameState expected, GameState actual) {
        Set<String> excludedFields = new HashSet<>(List.of(new String[]{"flop", "turn", "river", "holeCards"}));
        CompareGameStates(expected, actual, excludedFields);
    }
}
