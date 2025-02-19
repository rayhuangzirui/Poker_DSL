package roundmanager;

import libs.Card;
import libs.Rank;
import libs.Suit;

import java.util.*;
import java.util.function.Function;

public class FiveCardHand {
    private final Card[] cards;
    private final HandRank handRank;

    private FiveCardHand(Card[] cards, HandRank handRank) {
        if (cards == null || cards.length != 5) {
            throw new IllegalArgumentException("Cards must have 5 elements");
        }

        this.cards = cards;
        this.handRank = handRank;
    }

    public Card[] getCards() {
        return cards;
    }

    public HandRank getHandRank() {
        return handRank;
    }

    // TODO add support for tied pots
    public static int DetermineWinners(FiveCardHand[] hands) {
        int highestHandRank = -1;
        Set<Integer> winners = new HashSet<>();
        for (int i = 0; i < hands.length; i++) {
            FiveCardHand hand = hands[i];
            int ordinal = hand.getHandRank().ordinal();
            if (highestHandRank < ordinal) {
                highestHandRank = ordinal;
                winners.clear();
                winners.add(i);
            } else if (ordinal == highestHandRank) {
                winners.add(i);
            }
        }
        int[] ret = winners.stream()
                .mapToInt(Integer::intValue)
                .toArray();
        return ret[0];
    }

    public static FiveCardHand CreateBestHand(Card[] communityCards, Card[] holeCards) {
        if (communityCards == null || communityCards.length != 5) {
            throw new IllegalArgumentException("communityCards must have 5 elements");
        }
        if (holeCards == null || holeCards.length != 2) {
            throw new IllegalArgumentException("holeCards must have 2 elements");
        }

        Card[] cards = CombineAndSortCards(communityCards, holeCards);

        return CreateBestHand(cards);
    }

    public static FiveCardHand CreateBestHand(Card[] cards) {
        List<Function<Card[], FiveCardHand>> handCheckers = List.of(
                FiveCardHand::CreateRoyalFlush,
                FiveCardHand::CreateStraightFlush,
                FiveCardHand::CreateQuads,
                FiveCardHand::CreateFullHouse,
                FiveCardHand::CreateFlush,
                FiveCardHand::CreateStraight,
                FiveCardHand::CreateTrips,
                FiveCardHand::CreateTwoPair,
                FiveCardHand::CreatePair,
                FiveCardHand::CreateHighCard
        );
        for (Function<Card[], FiveCardHand> checker : handCheckers) {
            FiveCardHand bestHand = checker.apply(cards);
            if (bestHand != null) {
                return bestHand;
            }
        }
        return null;
    }

    private static FiveCardHand CreateRoyalFlush(Card[] cards) {
        FiveCardHand hand = CreateStraightFlush(cards);
        if (hand == null) {
            return null;
        }
        Set<Rank> ranks = new HashSet<>();
        for (Card card : hand.getCards()) {
            ranks.add(card.getRank());
        }
        if (ranks.containsAll(List.of(new Rank[]{
            Rank.ACE, Rank.KING, Rank.QUEEN, Rank.JACK, Rank.KING
        }))) {
            return hand;
        }
        return null;
    }

    private static FiveCardHand CreateStraightFlush(Card[] cards) {
        Map<Suit, List<Card>> suitMap = new HashMap<>();
        for (Card card : cards) {
            suitMap.computeIfAbsent(card.getSuit(), k -> new ArrayList<>()).add(card);
        }

        for (List<Card> suitCards : suitMap.values()) {
            if (suitCards.size() < 5) {
                continue;
            }
            FiveCardHand hand = CreateStraight(suitCards.toArray(new Card[0]));
            if (hand != null) {
                return hand;
            }
        }

        return null;
    }

    private static FiveCardHand CreateQuads(Card[] cards) {
        return null;
    }

    private static FiveCardHand CreateFullHouse(Card[] cards) {
        return null;
    }

    private static FiveCardHand CreateFlush(Card[] cards) {
        return null;
    }

    private static FiveCardHand CreateStraight(Card[] cards) {

        return null;
    }

    private static FiveCardHand CreateTrips(Card[] cards) {
        return null;
    }

    private static FiveCardHand CreateTwoPair(Card[] cards) {
        return null;
    }

    private static FiveCardHand CreatePair(Card[] cards) {
        return null;
    }

    private static FiveCardHand CreateHighCard(Card[] cards) {
        return null;
    }

    private static Card[] CombineAndSortCards(Card[] c1, Card[] c2) {
        Card[] combinedArray = new Card[c1.length + c2.length];
        System.arraycopy(c1, 0, combinedArray, 0, c1.length);
        System.arraycopy(c2, 0, combinedArray, c1.length, c2.length);
        Arrays.sort(combinedArray);
        return combinedArray;
    }
}
