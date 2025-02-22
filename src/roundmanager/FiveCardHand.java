package roundmanager;

import libs.Card;
import libs.Rank;
import libs.Suit;

import java.util.*;
import java.util.function.Function;

public class FiveCardHand implements Comparable<FiveCardHand> {
    private final Card[] cards;
    private HandRank handRank;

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

    public void setHandRank(HandRank handRank) {
        this.handRank = handRank;
    }

    // TODO add support for tied pots
    public static int DetermineWinners(FiveCardHand[] hands) {
        Set<Integer> winners = new HashSet<>();
        FiveCardHand winningHand = null;
        for (int i = 0; i < hands.length; i++) {
            FiveCardHand hand = hands[i];
            if (hand == null) {
                continue;
            }
            if (winningHand == null || winningHand.compareTo(hand) < 0) {
                winningHand = hand;
                winners.clear();
                winners.add(i);
            } else if (winningHand.compareTo(hand) == 0) {
                winners.add(i);
            }
        }
        int[] ret = winners.stream()
                .mapToInt(Integer::intValue)
                .toArray();
        return ret[0];
    }

    public static FiveCardHand MakeBestHand(Card[] communityCards, Card[] holeCards) {
        if (communityCards == null || communityCards.length != 5) {
            throw new IllegalArgumentException("communityCards must have 5 elements");
        }
        if (holeCards == null || holeCards.length != 2) {
            throw new IllegalArgumentException("holeCards must have 2 elements");
        }

        Card[] cards = CombineAndSortCards(communityCards, holeCards);

        return MakeBestHand(cards);
    }

    public static FiveCardHand MakeBestHand(Card[] cards) {
        List<Function<Card[], FiveCardHand>> handCheckers = List.of(
                FiveCardHand::MakeRoyalFlush,
                FiveCardHand::MakeStraightFlush,
                FiveCardHand::MakeQuads,
                FiveCardHand::MakeFullHouse,
                FiveCardHand::MakeFlush,
                FiveCardHand::MakeStraight,
                FiveCardHand::MakeTrips,
                FiveCardHand::MakeTwoPair,
                FiveCardHand::MakePair,
                FiveCardHand::MakeHighCard
        );
        for (Function<Card[], FiveCardHand> checker : handCheckers) {
            FiveCardHand bestHand = checker.apply(cards);
            if (bestHand != null) {
                return bestHand;
            }
        }
        return null;
    }

    private static FiveCardHand MakeRoyalFlush(Card[] cards) {
        FiveCardHand hand = MakeStraightFlush(cards);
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
            hand.setHandRank(HandRank.ROYAL_FLUSH);
            return hand;
        }
        return null;
    }

    private static FiveCardHand MakeStraightFlush(Card[] cards) {
        Map<Suit, List<Card>> suitMap = new HashMap<>();
        for (Card card : cards) {
            suitMap.computeIfAbsent(card.getSuit(), k -> new ArrayList<>()).add(card);
        }

        for (List<Card> suitCards : suitMap.values()) {
            if (suitCards.size() < 5) {
                continue;
            }
            FiveCardHand hand = MakeStraight(suitCards.toArray(new Card[0]));
            if (hand != null) {
                hand.setHandRank(HandRank.STRAIGHT_FLUSH);
                return hand;
            }
        }

        return null;
    }

    private static FiveCardHand MakeQuads(Card[] cards) {
        // TODO replace this if it doesn't work
        TreeMap<Rank, List<Card>> rankMap = new TreeMap<>(Collections.reverseOrder());
        for (Card card : cards) {
            rankMap.computeIfAbsent(card.getRank(), k -> new ArrayList<>()).add(card);
        }

        // Find quads
        List<Card> bestHand = null;
        for (Map.Entry<Rank, List<Card>> entry : rankMap.entrySet()) {
            List<Card> cardList = entry.getValue();
            if (cardList.size() == 4) {
                bestHand = cardList;
                rankMap.remove(entry.getKey());
                break;
            }
        }
        if (bestHand == null) {
            return null;
        }

        // Find kicker
        bestHand.add(rankMap.firstEntry().getValue().getFirst());
        return new FiveCardHand(bestHand.toArray(Card[]::new), HandRank.QUADS);
    }

    private static FiveCardHand MakeFullHouse(Card[] cards) {
        TreeMap<Rank, List<Card>> rankMap = CreateRankMap(cards);
        List<Card> trips = CreateHighestMatch(rankMap, 3);
        if (trips == null) {
            return null;
        }
        List<Card> pair = CreateHighestMatch(rankMap, 2);
        if (pair == null) {
            return null;
        }
        trips.addAll(pair);
        Card[] bestHand = trips.toArray(new Card[0]);
        return new FiveCardHand(bestHand, HandRank.FULL_HOUSE);
    }

    private static FiveCardHand MakeFlush(Card[] cards) {
        Map<Suit, List<Card>> suitMap = new HashMap<>();
        for (Card card : cards) {
            suitMap.computeIfAbsent(card.getSuit(), k -> new ArrayList<>()).add(card);
        }

        for (List<Card> suitCards : suitMap.values()) {
            if (suitCards.size() >= 5) {
                FiveCardHand ret = MakeHighCard(suitCards.toArray(new Card[0]));
                ret.setHandRank(HandRank.FLUSH);
                return ret;
            }
        }

        return null;
    }

    private static FiveCardHand MakeStraight(Card[] cards) {
        TreeMap<Rank, List<Card>> rankMap = CreateRankMap(cards);
        List<Card> straight = new ArrayList<>();
        Rank lastRank = null;
        for (Map.Entry<Rank, List<Card>> entry : rankMap.entrySet()) {
            Rank rank = entry.getKey();
            if (lastRank == null || rank.ordinal() != lastRank.ordinal() - 1) {
                straight.clear();
            }
            lastRank = rank;
            straight.add(entry.getValue().getFirst());
            if (straight.size() >= 5) {
                FiveCardHand ret = new FiveCardHand(straight.toArray(new Card[0]), HandRank.STRAIGHT);
                return ret;
            }
        }
        // Special case where Ace is bottom of straight
        if (straight.size() == 4 && straight.getLast().getRank() == Rank.TWO && rankMap.containsKey(Rank.ACE)) {
            straight.add(rankMap.get(Rank.ACE).getFirst());
            FiveCardHand ret = new FiveCardHand(straight.toArray(new Card[0]), HandRank.STRAIGHT);
            return ret;
        }
        return null;
    }

    private static FiveCardHand MakeTrips(Card[] cards) {
        TreeMap<Rank, List<Card>> rankMap = CreateRankMap(cards);
        List<Card> trips = CreateHighestMatch(rankMap, 3);
        List<Card> kickers = SelectHighestCards(rankMap, 2);
        if (trips == null || kickers.size() != 2) {
            return null;
        }
        trips.addAll(kickers);
        Card[] bestHand = trips.toArray(new Card[0]);
        return new FiveCardHand(bestHand, HandRank.TRIPS);
    }

    private static FiveCardHand MakeTwoPair(Card[] cards) {
        TreeMap<Rank, List<Card>> rankMap = CreateRankMap(cards);
        List<Card> pair1 = CreateHighestMatch(rankMap, 2);
        List<Card> pair2 = CreateHighestMatch(rankMap, 2);
        List<Card> kicker = SelectHighestCards(rankMap, 1);
        if (pair1 == null || pair2 == null || kicker.isEmpty()) {
            return null;
        }
        pair1.addAll(pair2);
        pair1.addAll(kicker);
        Card[] bestHand = pair1.toArray(new Card[0]);
        return new FiveCardHand(bestHand, HandRank.TWO_PAIR);
    }

    private static FiveCardHand MakePair(Card[] cards) {
        TreeMap<Rank, List<Card>> rankMap = CreateRankMap(cards);
        List<Card> pair = CreateHighestMatch(rankMap, 2);
        List<Card> kickers = SelectHighestCards(rankMap, 3);
        if (pair == null || kickers.isEmpty()) {
            return null;
        }
        pair.addAll(kickers);
        Card[] bestHand = pair.toArray(new Card[0]);
        return new FiveCardHand(bestHand, HandRank.PAIR);
    }

    private static FiveCardHand MakeHighCard(Card[] cards) {
        Card[] bestCards = SelectHighestCards(cards, 5);
        return new FiveCardHand(bestCards, HandRank.HIGH_CARD);
    }

    private static Card[] SelectHighestCards(Card[] cards, int nCards) {
        if (cards == null || cards.length < nCards) {
            throw new IllegalArgumentException("cards must have at least " + nCards + " cards");
        }
        Arrays.sort(cards);
        Card[] ret = Arrays.copyOfRange(cards, cards.length - nCards, cards.length);
        return ret;
    }

    private static List<Card> SelectHighestCards(TreeMap<Rank, List<Card>> rankMap, int nCards) {
        List<Card> bestCards = new ArrayList<>();
        for (List<Card> cards : rankMap.values()) {
            bestCards.addAll(cards.subList(0, Math.min(
                    nCards - bestCards.size(), cards.size()
            )));
            if (bestCards.size() == nCards) {
                return bestCards;
            }
        }
        throw new IllegalArgumentException("rankMap must have at least " + nCards + " cards");
    }

    private static TreeMap<Rank, List<Card>> CreateRankMap(Card[] cards) {
        TreeMap<Rank, List<Card>> rankMap = new TreeMap<>(Collections.reverseOrder());
        for (Card card : cards) {
            rankMap.computeIfAbsent(card.getRank(), k -> new ArrayList<>()).add(card);
        }
        return rankMap;
    }

    // Used to make pairs/trips, removes the entry from the rankMap
    private static List<Card> CreateHighestMatch(TreeMap<Rank, List<Card>> rankMap, int n) {
        List<Card> bestHand = null;
        for (Map.Entry<Rank, List<Card>> entry : rankMap.entrySet()) {
            List<Card> cardList = entry.getValue();
            if (cardList.size() > n) {
                System.out.println("Warning: Tried to create match, but better hand was found");
            }
            if (cardList.size() >= n) {
                bestHand = cardList.subList(0, n);
                if (bestHand.size() == cardList.size()) {
                    rankMap.remove(entry.getKey());
                } else {
                    rankMap.put(entry.getKey(), cardList.subList(n, cardList.size()));
                }
                break;
            }
        }
        return bestHand;
    }

    private static Card[] CombineAndSortCards(Card[] c1, Card[] c2) {
        Card[] combinedArray = new Card[c1.length + c2.length];
        System.arraycopy(c1, 0, combinedArray, 0, c1.length);
        System.arraycopy(c2, 0, combinedArray, c1.length, c2.length);
        combinedArray = Arrays.stream(combinedArray)
                .filter(Objects::nonNull) // Remove nulls
                .toArray(Card[]::new);
        Arrays.sort(combinedArray);
        return combinedArray;
    }

    @Override
    public int compareTo(FiveCardHand o) {
        if (this.handRank.ordinal() != o.handRank.ordinal()) {
            return this.handRank.ordinal() - o.handRank.ordinal();
        }
        switch (this.getHandRank()) {
            case PAIR: {
                return compareMultiMatch(this.getCards(), o.getCards(), new int[]{2});
            }
            case TWO_PAIR: {
                return compareMultiMatch(this.getCards(), o.getCards(), new int[]{2, 2});
            }
            case TRIPS: {
                return compareMultiMatch(this.getCards(), o.getCards(), new int[]{3});
            }
            case FULL_HOUSE: {
                return compareMultiMatch(this.getCards(), o.getCards(), new int[]{3, 2});
            }
            case QUADS: {
                return compareMultiMatch(this.getCards(), o.getCards(), new int[]{4});
            }
            case STRAIGHT, STRAIGHT_FLUSH, ROYAL_FLUSH: {
                return compareStraights(this.getCards(), o.getCards());
            }
            default: {
                // High card, flush
                return compareHighCards(this.getCards(), o.getCards());
            }
        }
    }

    private int compareHighCards(Card[] c1, Card[] c2) {
        Arrays.sort(c1);
        Arrays.sort(c2);
        for (int i  = c1.length - 1; i >= 0; i--) {
            int comparison = c1[i].getRank().compareTo(c2[i].getRank());
            if (comparison != 0) {
                return comparison;
            }
        }
        return 0;
    }

    private int compareMultiMatch(Card[] c1, Card[] c2, int[] matchSizes) {
        TreeMap<Rank, List<Card>> rankMap1 = CreateRankMap(c1);
        TreeMap<Rank, List<Card>> rankMap2 = CreateRankMap(c2);
        for (int n : matchSizes) {
            List<Card> highMatch1 = CreateHighestMatch(rankMap1, n);
            List<Card> highMatch2 = CreateHighestMatch(rankMap2, n);
            int comparison = highMatch1.getFirst().getRank().compareTo(highMatch2.getFirst().getRank());
            if (comparison != 0) {
                return comparison;
            }
        }
        return compareHighCards(c1, c2);
    }

    private int compareStraights(Card[] c1, Card[] c2) {
        TreeMap<Rank, List<Card>> rankMap1 = CreateRankMap(c1);
        TreeMap<Rank, List<Card>> rankMap2 = CreateRankMap(c2);

        boolean lowStraight1 = rankMap1.containsKey(Rank.ACE) && rankMap1.containsKey(Rank.TWO);
        boolean lowStraight2 = rankMap2.containsKey(Rank.ACE) && rankMap2.containsKey(Rank.TWO);

        // Handle special cases where ace is low card
        if (lowStraight1 && lowStraight2) {
            return 0;
        } else if (lowStraight1 && !lowStraight2) {
            return -1;
        } else if (!lowStraight1 && lowStraight2) {
            return 1;
        }
        return compareHighCards(c1, c2);
    }
}
