package libs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Deck implements Cloneable {
    List<Card> cards;

    public Deck(List<Card> cards) {
        this.cards = cards;
    }

    public Deck() {
        this.cards = MakeFreshDeck();
    }

    public List<Card> getCards() {
        return cards;
    }

    public List<Card> deal(int n) {
        if (cards.size() < n) {
            throw new IllegalArgumentException("Can not deal " + n + " cards when there are only " + cards.size() + " cards in deck");
        }
        List<Card> deal = new ArrayList<>(cards.subList(0, n));
        cards.subList(0, n).clear();
        return deal;
    }

    public Card deal() {
        List<Card> cards = this.deal(1);
        return cards.get(0);
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    private static List<Card> MakeFreshDeck() {
        List<Card> cards = new ArrayList<>();
        for (Rank r : Rank.values()) {
            for (Suit s : Suit.values()) {
                Card c = new Card(r, s);
                cards.add(c);
            }
        }
        return cards;
    }

    public static Deck MakeDeckWithoutCards(Card[]... cards) {
        List<Card> deck = MakeFreshDeck();
        for (Card[] cardArray : cards) {
            if (cardArray == null) {
                continue;
            }
            for (Card card : cardArray) {
                deck.remove(card);
            }
        }
        return new Deck(deck);
    }

    @Override
    public Deck clone() {
        List<Card> cards = new ArrayList<>();
        for (Card card : this.cards) {
            cards.add(card.clone());
        }
        return new Deck(cards);
    }
}
