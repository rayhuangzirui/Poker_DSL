package libs;

public enum Suit {
    D("D"),
    C("C"),
    H("H"),
    S("S");

    private final String symbol;

    Suit(String symbol) {
        this.symbol = symbol;
    }

    static public Suit fromSymbol(char c) {
        return  fromSymbol(String.valueOf(c));
    }

    static public Suit fromSymbol(String s) {
        s = s.toUpperCase();
        return switch (s) {
            case "D" -> D;
            case "C" -> C;
            case "H" -> H;
            case "S" -> S;
            default -> throw new IllegalArgumentException("Unknown suit provided: " + s);
        };
    }

    @Override
    public String toString() {
        return symbol;
    }
}
