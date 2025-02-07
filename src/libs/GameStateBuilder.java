package libs;

import libs.exceptions.InvalidGameStateException;
import player.IPlayer;

import java.util.Objects;

public class GameStateBuilder {
    IPlayer[] players;
    boolean[] folded;
    float[] balances;
    Card[] holeCards;
    Card[] flop;
    Card[] turn;
    Card[] river;
    float pot;
    Street street;
    int player_turn;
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

    public int getPlayer_turn() {
        return player_turn;
    }

    public void setPlayer_turn(int player_turn) {
        this.player_turn = player_turn;
    }

    public Action[] getActions() {
        return actions;
    }

    public void setActions(Action[] actions) {
        this.actions = actions;
    }

    public GameState build() throws InvalidGameStateException {
        GameState gs = new GameState();
        gs.setPlayers(players);
        gs.setFolded(Objects.requireNonNullElseGet(folded, () -> new boolean[players.length]));
        gs.setBalances(balances);
        gs.setHoleCards(holeCards);
        gs.setHoleCards(Objects.requireNonNullElseGet(holeCards, () -> new Card[players.length*2]));
        gs.setFlop(flop);
        gs.setTurn(turn);
        gs.setRiver(river);
        gs.setStreet(Objects.requireNonNullElseGet(street, () -> Street.PRE_FLOP));
        if (!GameState.Validate(gs)) {
            throw new InvalidGameStateException();
        }
        return gs;
    }
}
