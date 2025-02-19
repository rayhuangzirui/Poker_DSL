package ast.simulateGames;

import ast.Statement;
import ast.createGame.CreateGame;
import visitor.PokerVisitor;

import java.util.List;

public class SimulateGames extends Statement {
    private final CreateGame createGame;
    private final int numGames;
    private final List<EndCondition> optionalEndConditions;

    // Constructor with optional end condition
    public SimulateGames(CreateGame createGame, int numGames, List<EndCondition> optionalEndConditions) {
        this.createGame = createGame;
        this.numGames = numGames;
        this.optionalEndConditions = optionalEndConditions;
    }

    // Constructor without optional end condition
    public SimulateGames(CreateGame createGame, int numGames) {
        this.createGame = createGame;
        this.numGames = numGames;
        this.optionalEndConditions = null;
    }

    public CreateGame getCreateGame() {
        return createGame;
    }

    public String getGameName() {
        return createGame.getGameName();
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
