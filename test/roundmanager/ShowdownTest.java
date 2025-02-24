package roundmanager;


import libs.*;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import org.junit.jupiter.api.Test;
import player.IPlayer;
import mock.PlayerMock;
import static testutils.TestUtils.*;

import java.util.Arrays;

public class ShowdownTest extends RoundManagerTest {

    private void testShowdown(Card[] community, Card[] holeCards, int winner) throws Exception {
        for (Card card : community) {
            if (card ==  null) {
                throw new Exception("Community cards can not contain null for this test");
            }
        }
        for (Card card : holeCards) {
            if (card ==  null) {
                throw new Exception("Hole cards can not contain null for this test");
            }
        }
        if (community.length != 5) {
            throw new Exception("Community cards must have 5 elements for this test");
        }
        if (holeCards.length % 2 != 0) {
            throw new Exception("Hole cards must have an even number of elements for this test");
        }
        if (winner < 0 || winner >= holeCards.length / 2) {
            throw new Exception("Invalid winner for this test");
        }

        gsBuilder.setFlop(Arrays.copyOfRange(community, 0, 3));
        gsBuilder.setTurn(community[3]);
        gsBuilder.setRiver(community[4]);
        gsBuilder.setHoleCards(holeCards);

        PlayerMock[] players =  new PlayerMock[holeCards.length / 2];
        for (int i = 0; i < players.length; i++) {
            PlayerMock p =  new PlayerMock();
            p.setAction(new Call(10));
            players[i] = p;
        }
        gsBuilder.setPlayers(players);

        float[] balances = new float[players.length];
        Arrays.fill(balances, 100);
        gsBuilder.setBalances(balances.clone());

        float potSize = 123;
        gsBuilder.setPot(potSize);
        gsBuilder.setStreet(Street.SHOWDOWN);

        GameState gsInitial = gsBuilder.build();
        for (int i = 0; i < players.length; i++) {
            rm.handBetAmounts.put(i, potSize);
        }
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setWinnerIndex(winner);
        gsBuilder.setStreet(Street.ROUND_OVER);
        balances[winner] += 123;
        gsBuilder.setBalances(balances.clone());
        GameState gsExpected = gsBuilder.build();

        CompareGameStates(gsExpected, gsFinal);
    }

    @Test
    void testSimpleShowdown() throws InvalidGameStateException, InvalidActionException {
        p1.setAction(new Call(10));
        p2.setAction(new Call(10));

        float potSize = 123;
        gsBuilder.setPot(potSize);
        gsBuilder.setFlop(Card.MakeCards("AH 2D 3C"));
        gsBuilder.setTurn(new Card("KD"));
        gsBuilder.setRiver(new Card("QD"));
        gsBuilder.setHoleCards(Card.MakeCards("AC AD 7C 8C"));
        gsBuilder.setStreet(Street.SHOWDOWN);
        GameState gsInitial = gsBuilder.build();

        for (int i = 0; i < gsInitial.getPlayers().length; i++) {
            rm.handBetAmounts.put(i, potSize);
        }

        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setBalances(new float[]{223, 200});
        gsBuilder.setWinnerIndex(0);
        gsBuilder.setStreet(Street.ROUND_OVER);

        GameState gsExpected = gsBuilder.build();
        CompareGameStates(gsExpected, gsFinal);
    }

    @Test
    void test3PlayerShowdown() throws InvalidGameStateException, InvalidActionException {
        PlayerMock p3 = new PlayerMock();
        p1.setAction(new Call(10));
        p2.setAction(new Call(10));
        p3.setAction(new Call(10));

        float potSize = 123;
        gsBuilder.setPlayers(new IPlayer[]{p1, p2, p3});
        gsBuilder.setBalances(new float[]{100, 200, 300});
        gsBuilder.setPot(potSize);
        gsBuilder.setFlop(Card.MakeCards("AH 2D 3C"));
        gsBuilder.setTurn(new Card("KD"));
        gsBuilder.setRiver(new Card("QD"));
        gsBuilder.setHoleCards(Card.MakeCards("7C 8C AC AD 9H 10D"));
        gsBuilder.setStreet(Street.SHOWDOWN);
        GameState gsInitial = gsBuilder.build();

        for (int i = 0; i < gsInitial.getPlayers().length; i++) {
            rm.handBetAmounts.put(i, potSize);
        }
        GameState gsFinal = rm.playRound(gsInitial);

        gsBuilder.setBalances(new float[]{100, 323, 300});
        gsBuilder.setWinnerIndex(1);
        gsBuilder.setStreet(Street.ROUND_OVER);

        GameState gsExpected = gsBuilder.build();
        CompareGameStates(gsExpected, gsFinal);
    }

    @Test
    void testHighCards() throws Exception {
        testShowdown(
                Card.MakeCards("AH KH QS 5D 4C"),
                Card.MakeCards("10C 2D 2C 9C"),
                0
        );
    }

    @Test
    void testHighCards2() throws Exception {
        testShowdown(
                Card.MakeCards("3H KH QS 5D 4C"),
                Card.MakeCards("10C 2D AC 9C"),
                1
        );
    }

    @Test
    void testPair() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("AD QC 3H KD"),
                0
                );
    }

    @Test
    void testTiedPair() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("AD QC AC KD"),
                1
        );
    }

    @Test
    void test4Pair() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("3C QC 3H KD 7C KC 5D JS"),
                2
        );
    }

    @Test
    void testPairTwoPair() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("AC 5S AD 6S"),
                0
        );
    }

    @Test
    void testTwoPairs() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("AC 5S AD 7C"),
                1
        );
    }

    @Test
    void testPairTrips() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("3C 3S AD 6S"),
                0
        );
    }

    @Test
    void testTwoPairTrips() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("3C 3S AD 7H"),
                0
        );
    }

    @Test
    void testTrips() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("3C 3S 5D 5H"),
                1
        );
    }

    @Test
    void testTripStraight() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("2C 4S AD AS"),
                0
        );
    }

    @Test
    void testStraights() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3D 5C 7S 8C"),
                Card.MakeCards("2C 4S 6D 9S"),
                1
        );
    }

    @Test
    void testStraights2() throws Exception {
        testShowdown(
                Card.MakeCards("AH 2D 3C 4S 9C"),
                Card.MakeCards("4C 5S 5D 6S"),
                1
        );
    }

    @Test
    void testFlushStraight() throws Exception {
        testShowdown(
                Card.MakeCards("AC 3H 5C 7H 8H"),
                Card.MakeCards("2H 4H 6D 9S"),
                0
        );
    }

    @Test
    void testFlushes() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3H 5C 7S 8H"),
                Card.MakeCards("2H 4H KH 9H"),
                1
        );
    }

    @Test
    void testFlushFullHouse() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3H 5C 8S 8H"),
                Card.MakeCards("KH QH 8D 5H"),
                1
        );
    }

    @Test
    void testFullHouses() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3H 5C 8S 8H"),
                Card.MakeCards("AC AS 8D 5H"),
                0
        );
    }

    @Test
    void testFullHouseQuads() throws Exception {
        testShowdown(
                Card.MakeCards("AH 3H 5C 8S 8H"),
                Card.MakeCards("AC AS 8C 8D"),
                1
        );
    }

    @Test
    void testQuads() throws Exception {
        testShowdown(
                Card.MakeCards("AH AD 5C 8S 8H"),
                Card.MakeCards("AC AS 8C 8D"),
                0
        );
    }

    @Test
    void testQuadsStraightFlush() throws Exception {
        testShowdown(
                Card.MakeCards("AS 3S 5S 8C 8S"),
                Card.MakeCards("2S 4S 8H 8D"),
                0
        );
    }

    @Test
    void testFullHouseStraightFlush() throws Exception {
        testShowdown(
                Card.MakeCards("AS 3S 5S 8C 8S"),
                Card.MakeCards("2S 4S 8D 5H"),
                0
        );
    }

    @Test
    void testStraightFlushes() throws Exception {
        testShowdown(
                Card.MakeCards("AC 4C 5H 8S 8C"),
                Card.MakeCards("2C 3C 6C 7C"),
                1
        );
    }

    @Test
    void testStraightFlush() throws Exception {
        testShowdown(
                Card.MakeCards("4C 5C 8D 8C 8S"),
                Card.MakeCards("5D 5S 6C 7C"),
                1
        );
    }

    @Test
    void testStraightFlush2() throws Exception {
        testShowdown(
                Card.MakeCards("5H 7D 7C 8C 9C"),
                Card.MakeCards("5D 5S 5C 6C"),
                1
        );
    }

    @Test
    void testRoyalFlushStraightFlush() throws Exception {
        testShowdown(
                Card.MakeCards("AD KD QD 2D 3D"),
                Card.MakeCards("4D 5D JD 10D"),
                1
        );
    }

    @Test
    void testPairTripsStraight() throws Exception {
        testShowdown(
                Card.MakeCards("AD 3C 3D 6H 7S"),
                Card.MakeCards("AS KD 3H KS 4S 5D"),
                2
        );
    }

    @Test
    void testStraightWrapAround() throws Exception {
        testShowdown(
                Card.MakeCards("AD 2C 8D 9H KS"),
                Card.MakeCards("3H 4C JH QH 10S 9D"),
                2
        );
    }

    @Test
    void testPocketPair() throws Exception {
        testShowdown(
                Card.MakeCards("AD 2C 8D 9H KS"),
                Card.MakeCards("3H 4C 10C JH 4S 4D"),
                2
        );
    }
}
