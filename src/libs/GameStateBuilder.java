package libs;

import libs.exceptions.InvalidGameStateException;
import player.IPlayer;

import java.util.Objects;

public class GameStateBuilder {
    IPlayer[] players;
    float[] maxWinnings; // Represents max amount player can win from pot
    boolean[] folded;
    boolean[] isAllIn;
    float[] balances;
    Card[] holeCards;
    float SB;
    float BB;
    Card[] flop;
    Card turn;
    Card river;
    float pot;
    float currentBet;
    Street street;
    int winnerIndex;
    Action[] actions;
    Deck deck;

    public IPlayer[] getPlayers() {
        return players;
    }

    public void setPlayers(IPlayer[] players) {
        this.players = players;
    }

    public float[] getMaxWinnings() {
        return maxWinnings;
    }

    public void setMaxWinnings(float[] maxWinnings) {
        this.maxWinnings = maxWinnings;
    }

    public boolean[] getFolded() {
        return folded;
    }

    public void setFolded(boolean[] folded) {
        this.folded = folded;
    }

    public boolean[] getIsAllIn() {
        return isAllIn;
    }

    public void setIsAllIn(boolean[] isAllIn) {
        this.isAllIn = isAllIn;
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

    public Card getTurn() {
        return turn;
    }

    public void setTurn(Card turn) {
        this.turn = turn;
    }

    public Card getRiver() {
        return river;
    }

    public void setRiver(Card river) {
        this.river = river;
    }

    public float getPot() {
        return pot;
    }

    public void setPot(float pot) {
        this.pot = pot;
    }

    public float getCurrentBet() {
        return currentBet;
    }

    public void setCurrentBet(float currentBet) {
        this.currentBet = currentBet;
    }

    public Street getStreet() {
        return street;
    }

    public void setStreet(Street street) {
        this.street = street;
    }

    public int getWinnerIndex() {
        return winnerIndex;
    }

    public void setWinnerIndex(int winnerIndex) {
        this.winnerIndex = winnerIndex;
    }

    public Action[] getActions() {
        return actions;
    }

    public void setActions(Action[] actions) {
        this.actions = actions;
    }

    public Deck getDeck() {
        return deck;
    }

    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    public GameState build() throws InvalidGameStateException {
        GameState gs = new GameState();
        gs.setPlayers(getPlayers());
        gs.setMaxWinnings(Objects.requireNonNullElseGet(getMaxWinnings(), () -> new float[players.length]));
        gs.setFolded(Objects.requireNonNullElseGet(getFolded(), () -> new boolean[players.length]));
        gs.setIsAllIn(Objects.requireNonNullElseGet(getIsAllIn(), () -> new boolean[players.length]));
        gs.setBalances(getBalances());
        gs.setHoleCards(getHoleCards());
        gs.setSB(getSB());
        gs.setBB(getBB());
        gs.setHoleCards(Objects.requireNonNullElseGet(getHoleCards(), () -> new Card[players.length*2]));
        gs.setFlop(getFlop());
        gs.setTurn(getTurn());
        gs.setRiver(getRiver());
        gs.setPot(getPot());
        gs.setWinnerIndex(getWinnerIndex());
        gs.setStreet(Objects.requireNonNullElseGet(getStreet(), () -> Street.PRE_FLOP));
        gs.setActions(getActions());
        gs.setCurrentBet(getCurrentBet());
        gs.setDeck(Objects.requireNonNullElseGet(getDeck(), () -> Deck.MakeDeckWithoutCards(getHoleCards(), getFlop(), new Card[]{getTurn()}, new Card[]{getRiver()})));
        if (!GameState.Validate(gs)) {
            throw new InvalidGameStateException(gs);
        }
        return gs;
    }
}
