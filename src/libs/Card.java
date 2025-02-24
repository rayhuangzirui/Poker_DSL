package libs;

import java.util.Arrays;
import java.util.Objects;

public class Card implements Comparable<Card>, Cloneable {
    private final Rank rank;
    private final Suit suit;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public Card(String s) {
        if (s.startsWith("10")) {
            this.rank = Rank.fromSymbol(s.substring(0, 2));
            this.suit = Suit.fromSymbol(s.substring(2, 3));
        } else {
            this.rank = Rank.fromSymbol(s.charAt(0));
            this.suit = Suit.fromSymbol(s.charAt(1));
        }
    }

    // "Symbols" should be space seperated list of cards (eg. "AH 4D QC")
    public static Card[] MakeCards(String symbols) {
        return Arrays.stream(symbols.split(" ")).map(Card::new).toArray(Card[]::new);
    }

    public Rank getRank() {
        return rank;
    }

    public Suit getSuit() {
        return suit;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        return rank == card.rank && suit == card.suit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }

    @Override
    public String toString() {
        return rank.toString() + suit.toString();
    }

    @Override
    public int compareTo(Card o) {
        if (rank.ordinal() == o.rank.ordinal()) {
            return suit.ordinal() - o.suit.ordinal();
        }
        return Integer.compare(rank.ordinal(), o.rank.ordinal());
    }

    @Override
    public Card clone() {
        Card clone = new Card(getRank(), getSuit());
        return clone;
    }
}
