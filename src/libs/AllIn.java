package libs;

import java.util.Objects;

public class AllIn extends Action{
    float amount;

    public AllIn(float amount){
        this.amount = amount;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        AllIn allIn = (AllIn) o;
        return Float.compare(amount, allIn.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(amount);
    }
}
