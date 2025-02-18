package libs;

import java.util.Objects;

public class Call extends Action {
    private final float amount;

    public Call(float amount) {
        this.amount = amount;
    }

    public float getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Call call = (Call) o;
        return Float.compare(amount, call.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(amount);
    }
}
