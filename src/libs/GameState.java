package libs;

import player.IPlayer;
import roundmanager.FiveCardHand;
import roundmanager.HandRank;

import java.util.*;

public class GameState {
    IPlayer[] players;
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
    int winnerIndex; // TODO add support for multiple winners
    Action[] actions;
    Deck deck;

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

    @Override
    public GameState clone() {
        GameState gs = new GameState();
        gs.setPlayers(Arrays.copyOf(getPlayers(), getPlayers().length));

        // deep copy of array<primitive>
        gs.setFolded(getFolded() != null ? Arrays.copyOf(getFolded(), getFolded().length) : null);
        gs.setIsAllIn(getIsAllIn() != null ? Arrays.copyOf(getIsAllIn(), getIsAllIn().length) : null);
        gs.setBalances(getBalances() != null ? Arrays.copyOf(getBalances(), getBalances().length) : null);

        // this copied references
//        gs.setFolded(getFolded());
//        gs.setIsAllIn(getIsAllIn());
//        gs.setBalances(getBalances());
        gs.setHoleCards(Arrays.copyOf(getHoleCards(), getHoleCards().length));
        gs.setSB(getSB());
        gs.setBB(getBB());
        gs.setFlop(getFlop() != null ? Arrays.copyOf(getFlop(), getFlop().length) : getFlop());
        gs.setTurn(getTurn());
        gs.setRiver(getRiver());
        gs.setPot(getPot());
        gs.setCurrentBet(getCurrentBet());
        gs.setStreet(getStreet());
        gs.setWinnerIndex(getWinnerIndex());
        gs.setActions(getActions() != null ? Arrays.copyOf(getActions(), getActions().length) : getActions());
        gs.setDeck(getDeck().clone());
        return gs;
    }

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
        checkDuplicateCards(gs,  errors);
        if (errors.toString().isEmpty()) {
            return true;
        }
        System.err.println("Error with validating game state: \n" + errors);
        return false;
    }

    private static void checkDuplicateCards(GameState gs, StringBuilder errors) {
        Set<Card> duplicates = new HashSet<>();
        List<Card> cardsToCheck = new ArrayList<>();
        cardsToCheck.addAll(Arrays.stream(gs.getHoleCards()).toList());
        if (gs.getFlop() != null) {
            cardsToCheck.addAll(Arrays.stream(gs.getFlop()).toList());
        }
        cardsToCheck.add(gs.getTurn());
        cardsToCheck.add(gs.getRiver());
        cardsToCheck.addAll(gs.deck.getCards());
        cardsToCheck = cardsToCheck.stream().filter(Objects::nonNull).toList();

        for (Card card : cardsToCheck) {
            if (duplicates.contains(card)) {
                errors.append("Duplicate card in gamestate: " + card.toString() + "\n");
            }
            duplicates.add(card);
        }
    }

    public float getBalance(int playerIndex) {
        return balances[playerIndex];
    }

    public float calcStrength(int playerIndex) {
        Card[] communityCards = new Card[5];
        System.arraycopy(getFlop(), 0, communityCards, 0, 3);
        communityCards[3] = getTurn();
        communityCards[4] = getRiver();
        Card[] holeCards = new Card[2];
        System.arraycopy(getHoleCards(), playerIndex * 2, holeCards, 0, 2);
        FiveCardHand h = FiveCardHand.MakeBestHand(communityCards, holeCards);
        return 100 * ((float) h.getHandRank().ordinal() / HandRank.ROYAL_FLUSH.ordinal());
    }
}

