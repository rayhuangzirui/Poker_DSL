package libs;

import java.util.Objects;

public class Bet extends Action {
    private final float amount;

    public Bet(float amount) {
        this.amount = amount;
    }

    public float getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Bet bet = (Bet) o;
        return Float.compare(amount, bet.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(amount);
    }
}
