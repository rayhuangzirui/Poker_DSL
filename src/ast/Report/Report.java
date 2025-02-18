package ast.Report;

import ast.Statement;
import visitor.PokerVisitor;

public class Report extends Statement {
    private final String gameName;

    public Report(String gameName) {
        this.gameName = gameName;
    }

    public String getGameName() {
        return gameName;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
