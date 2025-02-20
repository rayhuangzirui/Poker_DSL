package ast.simulateGames;

import ast.Statement;
import visitor.PokerVisitor;

import java.util.List;

public class SimulateGames extends Statement {
    private final String gameName;
    private final int numGames;
    private final List<EndCondition> optionalEndConditions;

    // Constructor with optional end condition
    public SimulateGames(String gameName, int numGames, List<EndCondition> optionalEndConditions) {
        this.gameName = gameName;
        this.numGames = numGames;
        this.optionalEndConditions = optionalEndConditions;
    }

    // Constructor without optional end condition
    public SimulateGames(String gameName, int numGames) {
        this.gameName = gameName;
        this.numGames = numGames;
        this.optionalEndConditions = null;
    }

    public String getGameName() {
        return gameName;
    }

    public int getNumGames() {
        return numGames;
    }

    public List<EndCondition> getEndConditions() {
        return optionalEndConditions;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
