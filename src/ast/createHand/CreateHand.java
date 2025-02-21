package ast.createHand;

import ast.Statement;
import ast.createHand.handConfig.HandConfig;
import ast.Node;
import visitor.PokerVisitor;

import java.util.List;


public class CreateHand extends Statement {
    private final String handName;
    private final List<String> players;
    private final List<Integer> balances;
    private final List<HandConfig> handConfigs; // Optional card configurations

    /**
     * Constructs a CreateHand node with both mandatory fields (players and balances)
     * and an optional list of HandConfig nodes (e.g., Hole Cards, Flop, Turn, River).
     *
     * @param handName    The name of the hand.
     * @param players     The list of player names.
     * @param balances    The list of balances corresponding to the players.
     * @param handConfigs The optional hand configuration nodes.
     */
    public CreateHand(String handName, List<String> players, List<Integer> balances, List<HandConfig> handConfigs) {
        this.handName = handName;
        this.players = players;
        this.balances = balances;
        this.handConfigs = handConfigs;
    }

    /**
     * Constructs a CreateHand node using only the mandatory fields.
     * Optional hand configuration nodes will be considered omitted.
     *
     * @param handName The name of the hand.
     * @param players  The list of player names.
     * @param balances The list of balances corresponding to the players.
     */
    public CreateHand(String handName, List<String> players, List<Integer> balances) {
        this(handName, players, balances, null);
    }

    public String getHandName() {
        return handName;
    }

    public List<String> getPlayers() {
        return players;
    }

    public List<Integer> getBalances() {
        return balances;
    }

    public List<HandConfig> getHandConfigs() {
        return handConfigs;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
