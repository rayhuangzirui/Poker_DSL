package visitor;
import ast.*;

public class PokerBaseVisitor<T, U> implements PokerVisitor<T, U> {
    @Override
    public U visit(Program p, T t) {
        return null;
    }
}
