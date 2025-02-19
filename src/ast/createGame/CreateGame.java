package ast.createGame;

import ast.Node;
import ast.createPlayer.CreatePlayer;
import visitor.PokerVisitor;

import java.util.List;

public class CreateGame extends Node {
    private final String GameName;
    private final List<CreatePlayer> playerNames;
    private final List<Integer> playerBalances;

    public CreateGame(String GameName, List<CreatePlayer> playerNames, List<Integer> playerBalances) {
        this.GameName = GameName;
        this.playerNames = playerNames;
        this.playerBalances = playerBalances;
    }

    public String getGameName() {
        return GameName;
    }

    public List<CreatePlayer> getPlayerNames() {
        return playerNames;
    }

    public List<Integer> getPlayerBalances() {
        return playerBalances;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
