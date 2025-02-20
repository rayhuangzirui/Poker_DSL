package libs;

import java.util.HashMap;
import java.util.Map;

public enum Rank {
    TWO(2, "2"),
    THREE(3, "3"),
    FOUR(4, "4"),
    FIVE(5, "5"),
    SIX(6, "6"),
    SEVEN(7, "7"),
    EIGHT(8, "8"),
    NINE(9, "9"),
    TEN(10, "10"),
    JACK(11, "J"),
    QUEEN(12, "Q"),
    KING(13, "K"),
    ACE(14, "A");

    private final int value;
    private final String symbol;
    private static final Map<String, Rank> SYMBOL_TO_RANK = new HashMap<>();

    static {
        for (Rank rank : values()) {
            SYMBOL_TO_RANK.put(rank.symbol, rank);
        }
    }

    Rank(int value, String symbol) {
        this.value = value;
        this.symbol = symbol;
    }

    static Rank fromSymbol(char c) {
        return Rank.fromSymbol(String.valueOf(c));
    }

    static Rank fromSymbol(String symbol) {
        Rank ret = SYMBOL_TO_RANK.get(symbol.toUpperCase());
        if (ret == null) {
            throw new IllegalArgumentException("Unknown rank provided: " + symbol);
        }
        return ret;
    }

    public int getValue() {
        return value;
    }

    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return symbol;
    }
}