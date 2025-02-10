package libs;

import player.IPlayer;

import java.util.Arrays;
import java.util.Objects;

public class GameState {
    public IPlayer[] getPlayers() {
        return players;
    }

    public boolean[] getFolded() {
        return folded;
    }

    public void setFolded(boolean[] folded) {
        this.folded = folded;
    }

    public void setPlayers(IPlayer[] players) {
        this.players = players;
    }

    public float[] getInitialBalances() { return initialBalances; }

    public void setInitialBalances(float[] initialBalances) { this.initialBalances = initialBalances; }

    public float[] getBalances() {
        return balances;
    }

    public void setBalances(float[] balances) {
        this.balances = balances;
    }

    public Card[] getHoleCards() {
        return holeCards;
    }

    public void setHoleCards(Card[] hole_cards) {
        this.holeCards = hole_cards;
    }

    public float getSB() {
        return SB;
    }

    public void setSB(float SB) {
        this.SB = SB;
    }

    public float getBB() {
        return BB;
    }

    public void setBB(float BB) {
        this.BB = BB;
    }

    public Card[] getFlop() {
        return flop;
    }

    public void setFlop(Card[] flop) {
        this.flop = flop;
    }

    public Card[] getTurn() {
        return turn;
    }

    public void setTurn(Card[] turn) {
        this.turn = turn;
    }

    public Card[] getRiver() {
        return river;
    }

    public void setRiver(Card[] river) {
        this.river = river;
    }

    public float getPot() {
        return pot;
    }

    public void setPot(float pot) {
        this.pot = pot;
    }

    public Street getStreet() {
        return street;
    }

    public void setStreet(Street street) {
        this.street = street;
    }

    public int getPlayerTurn() {
        return playerTurn;
    }

    public void setPlayerTurn(int playerTurn) {
        this.playerTurn = playerTurn;
    }

    public Action[] getActions() {
        return actions;
    }

    public void setActions(Action[] actions) {
        this.actions = actions;
    }

    @Override
    public GameState clone() {
        GameState gs = new GameState();
        gs.setPlayers(getPlayers());
        gs.setFolded(getFolded());
        gs.setInitialBalances(getInitialBalances());
        gs.setBalances(getBalances());
        gs.setHoleCards(getHoleCards());
        gs.setSB(getSB());
        gs.setBB(getBB());
        gs.setFlop(getFlop());
        gs.setTurn(getTurn());
        gs.setRiver(getRiver());
        gs.setStreet(getStreet());
        gs.setActions(getActions());
        return gs;
    }

    IPlayer[] players;
    boolean[] folded;
    float[] initialBalances;
    float[] balances;
    Card[] holeCards;
    float SB;
    float BB;
    Card[] flop;
    Card[] turn;
    Card[] river;
    float pot;
    Street street;
    int playerTurn;
    Action[] actions;

    public static boolean Validate(GameState gs) {
        StringBuilder errors = new StringBuilder();
        if (gs.getPlayers().length != gs.getBalances().length) {
            errors.append("Player count (" +
                    gs.getPlayers().length +
                    ") does not match balance count (" +
                    gs.getBalances().length +
                    ") \n");
        };
        if (gs.getPlayers().length != gs.getInitialBalances().length) {
            errors.append("Player count (" +
                    gs.getPlayers().length +
                    ") does not match initial balance count (" +
                    gs.getInitialBalances().length +
                    ") \n");
        };
        if (gs.getHoleCards().length != 0 && gs.getHoleCards().length != 2*gs.getPlayers().length) {
            errors.append("Player count (" + gs.getPlayers().length +
                    ") does not match expected hole cards count (" + gs.getHoleCards().length +
                    ") \n");
        };
        if (gs.getFolded().length != gs.getPlayers().length) {
            errors.append("Player count (" +
                    gs.getPlayers().length +
                    ") does not match fold count (" +
                    gs.getFolded().length +
                    ") \n");
        };
        if (errors.toString().isEmpty()) {
            return true;
        }
        System.out.println("Error with validating game state: \n" + errors);
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        GameState gameState = (GameState) o;
        return Float.compare(getSB(), gameState.getSB()) == 0 && Float.compare(getBB(), gameState.getBB()) == 0 && Float.compare(getPot(), gameState.getPot()) == 0 && getPlayerTurn() == gameState.getPlayerTurn() && Objects.deepEquals(getPlayers(), gameState.getPlayers()) && Objects.deepEquals(getFolded(), gameState.getFolded()) && Objects.deepEquals(getInitialBalances(), gameState.getInitialBalances()) && Objects.deepEquals(getBalances(), gameState.getBalances()) && Objects.deepEquals(getHoleCards(), gameState.getHoleCards()) && Objects.deepEquals(getFlop(), gameState.getFlop()) && Objects.deepEquals(getTurn(), gameState.getTurn()) && Objects.deepEquals(getRiver(), gameState.getRiver()) && getStreet() == gameState.getStreet() && Objects.deepEquals(getActions(), gameState.getActions());
    }

    @Override
    public int hashCode() {
        return Objects.hash(Arrays.hashCode(getPlayers()), Arrays.hashCode(getFolded()), Arrays.hashCode(getInitialBalances()), Arrays.hashCode(getBalances()), Arrays.hashCode(getHoleCards()), getSB(), getBB(), Arrays.hashCode(getFlop()), Arrays.hashCode(getTurn()), Arrays.hashCode(getRiver()), getPot(), getStreet(), getPlayerTurn(), Arrays.hashCode(getActions()));
    }
}

