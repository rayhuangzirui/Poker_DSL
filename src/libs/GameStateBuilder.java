package libs;

import libs.exceptions.InvalidGameStateException;
import player.IPlayer;

import java.util.Objects;

public class GameStateBuilder {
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

    public IPlayer[] getPlayers() {
        return players;
    }

    public void setPlayers(IPlayer[] players) {
        this.players = players;
    }

    public boolean[] getFolded() {
        return folded;
    }

    public void setFolded(boolean[] folded) {
        this.folded = folded;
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

    public void setHoleCards(Card[] holeCards) {
        this.holeCards = holeCards;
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

    public GameState build() throws InvalidGameStateException {
        GameState gs = new GameState();
        gs.setPlayers(getPlayers());
        gs.setFolded(Objects.requireNonNullElseGet(getFolded(), () -> new boolean[players.length]));
        gs.setInitialBalances(getInitialBalances());
        gs.setBalances(getBalances());
        gs.setHoleCards(getHoleCards());
        gs.setSB(getSB());
        gs.setBB(getBB());
        gs.setHoleCards(Objects.requireNonNullElseGet(getHoleCards(), () -> new Card[players.length*2]));
        gs.setFlop(getFlop());
        gs.setTurn(getTurn());
        gs.setRiver(getRiver());
        gs.setPot(getPot());
        gs.setPlayerTurn(getPlayerTurn());
        gs.setStreet(Objects.requireNonNullElseGet(getStreet(), () -> Street.PRE_FLOP));
        gs.setActions(getActions());
        if (!GameState.Validate(gs)) {
            throw new InvalidGameStateException();
        }
        return gs;
    }
}
