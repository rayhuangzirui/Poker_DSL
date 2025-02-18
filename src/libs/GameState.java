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

    public float getCurrentBet() {
        return currentBet;
    }

    public void setCurrentBet(float currentBet) {
        this.currentBet = currentBet;
    }

    @Override
    public GameState clone() {
        GameState gs = new GameState();
        gs.setPlayers(getPlayers());
        gs.setFolded(getFolded());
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        GameState gameState = (GameState) o;
        return Float.compare(SB, gameState.SB) == 0 && Float.compare(BB, gameState.BB) == 0 && Float.compare(pot, gameState.pot) == 0 && playerTurn == gameState.playerTurn && Objects.deepEquals(players, gameState.players) && Objects.deepEquals(folded, gameState.folded) && Objects.deepEquals(balances, gameState.balances) && Objects.deepEquals(holeCards, gameState.holeCards) && Objects.deepEquals(flop, gameState.flop) && Objects.deepEquals(turn, gameState.turn) && Objects.deepEquals(river, gameState.river) && street == gameState.street && Objects.deepEquals(actions, gameState.actions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Arrays.hashCode(players), Arrays.hashCode(folded), Arrays.hashCode(balances), Arrays.hashCode(holeCards), SB, BB, Arrays.hashCode(flop), Arrays.hashCode(turn), Arrays.hashCode(river), pot, street, playerTurn, Arrays.hashCode(actions));
    }

    IPlayer[] players;
    boolean[] folded;
    float[] balances;
    Card[] holeCards;
    float SB;
    float BB;
    Card[] flop;
    Card[] turn;
    Card[] river;
    float pot;
    float currentBet;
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
}

