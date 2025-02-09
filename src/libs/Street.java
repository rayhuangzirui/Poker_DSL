package libs;

public enum Street {
    PRE_FLOP, FLOP, TURN, RIVER, SHOWDOWN, ROUND_OVER;

    public Street getNext() {
        int nextOrdinal = this.ordinal() + 1;
        if (nextOrdinal >= values().length) {
            return null;
        }
        return values()[nextOrdinal];
    }
}
