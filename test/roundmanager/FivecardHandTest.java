package roundmanager;

import libs.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

public class FivecardHandTest {

    private void testNoDuplicate(String cards) {
        String[] words = cards.split(" "); // Split by spaces
        Set<String> seen = new HashSet<>();

        for (String word : words) {
            if (!seen.add(word)) {
                Assertions.fail("Duplicate card: " + word);
            }
        }
    }

    private void testHandSimple(String bestCards, HandRank handRank) throws Exception {
        testNoDuplicate(bestCards);
        Card[] cards = Card.MakeCards(bestCards);
        if (cards.length != 5) {
            throw new Exception("Invalid cards provided");
        }
        FiveCardHand h = FiveCardHand.CreateBestHand(cards);

        Arrays.sort(cards, Comparator.comparing(Card::getRank));
        Arrays.sort(h.getCards(), Comparator.comparing(Card::getRank));
        Assertions.assertEquals(cards, h.getCards());
        Assertions.assertEquals(handRank, h.getHandRank());
    }

    private void testHandGame(String community, String hole, String best, HandRank handRank) throws Exception {
        testNoDuplicate(community + " " + hole);
        Card[] communityCards = Card.MakeCards(community);
        Card[] holeCards = Card.MakeCards(hole);
        Card[] bestCards = Card.MakeCards(best);
        if (bestCards.length != 5) {
            throw new Exception("Invalid best cards provided");
        }
        FiveCardHand h = FiveCardHand.CreateBestHand(communityCards, holeCards);

        Arrays.sort(bestCards, Comparator.comparing(Card::getRank));
        Arrays.sort(h.getCards(), Comparator.comparing(Card::getRank));
        Assertions.assertEquals(bestCards, h.getCards());
        Assertions.assertEquals(handRank, h.getHandRank());
    }

    @Test
    public void testSimpleHighCard() throws Exception {
        testHandSimple("AH 2C 3D 8C 10D", HandRank.HIGH_CARD);
    }

    @Test
    public void testSimpleHighCard2() throws Exception {
        testHandSimple("AH 2C 3D QC KD", HandRank.HIGH_CARD);
    }

    @Test
    public void testSimplePair() throws Exception {
        testHandSimple("AH 2C 3D 10C 10D", HandRank.PAIR);
    }

    @Test
    public void testSimple2Pair() throws Exception {
        testHandSimple("AH 3C 3D 10C 10D", HandRank.TWO_PAIR);
    }

    @Test
    public void testSimpleTrips() throws Exception {
        testHandSimple("AH 3C 3D 3C 10D", HandRank.TRIPS);
    }

    @Test
    public void testSimpleStraight() throws Exception {
        testHandSimple("AH 2C 3D 4C 5D", HandRank.STRAIGHT);
    }

    @Test
    public void testSimpleFlush() throws Exception {
        testHandSimple("AD 2D 3D 9D 5D", HandRank.FLUSH);
    }

    @Test
    public void testSimpleQuads() throws Exception {
        testHandSimple("AH AC AD AC 2D", HandRank.QUADS);
    }

    @Test
    public void testSimpleStraightFlush() throws Exception {
        testHandSimple("AH 2H 3H 4H 5H", HandRank.STRAIGHT_FLUSH);
    }

    @Test
    public void testSimpleRoyalFLush() throws Exception {
        testHandSimple("10S JS QS KS AS", HandRank.STRAIGHT_FLUSH);
    }




    @Test
    public void testGameHighCard() throws Exception {
        testHandGame(
                "QH KD AS 2C 3C",
                "7S 8D",
                "AS KD QH 8D 7S",
                HandRank.HIGH_CARD);
    }

    @Test
    public void testGamePair() throws Exception {
        testHandGame(
                "QH KD AS 7C 3C",
                "7S 8D",
                "AS KD QH 7C 7S",
                HandRank.PAIR);
    }

    @Test
    public void testGame2Pair() throws Exception {
        testHandGame(
                "QH KD AS 7C 8C",
                "7S 8D",
                "AS 8D 8C 7C 7S",
                HandRank.TWO_PAIR);
    }

    @Test
    public void testGameTrips() throws Exception {
        testHandGame(
                "QH KD 10S 7C 3C",
                "QS QD",
                "10S KD QH QD QS",
                HandRank.TRIPS);
    }

    @Test
    public void testGameStraight() throws Exception {
        testHandGame(
                "AH 4D 5S 7C 3C",
                "2S 3H",
                "AH 2S 3H 4D 5S",
                HandRank.STRAIGHT);
    }

    @Test
    public void testGameFlush() throws Exception {
        testHandGame(
                "AH QD 10H 7H 3H",
                "KH QH",
                "AH KH QH 10H 7H",
                HandRank.FLUSH);
    }

    @Test
    public void testGameQuads() throws Exception {
        testHandGame(
                "AH 2D 2H 7H 3H",
                "2S 2C",
                "2D 2H 2C 2S AH",
                HandRank.QUADS);
    }

    @Test
    public void testGameStraightFlush() throws Exception {
        testHandGame(
                "AS 2D 2S 3S 4D",
                "4S 5S",
                "AS 2S 3S 4S 5S",
                HandRank.STRAIGHT_FLUSH);
    }

    @Test
    public void testGameStraightFlush2() throws Exception {
        testHandGame(
                "AS 2S 3S QS KS",
                "4S 5S",
                "AS 2S 3S 4S 5S",
                HandRank.STRAIGHT_FLUSH);
    }

    @Test
    public void testGameStraightFlush3() throws Exception {
        testHandGame(
                "AS 2S 3S 4S 5S",
                "QS KS",
                "AS 2S 3S 4S 5S",
                HandRank.STRAIGHT_FLUSH);
    }

    @Test
    public void testRoyalFlush() throws Exception {
        testHandGame(
                "10D QD JQ KQ 9D",
                "AD 2D",
                "10D QD JD QD KD AD",
                HandRank.ROYAL_FLUSH);
    }
}
