package roundmanager;

import libs.*;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import player.IPlayer;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class RoundManager implements IRoundManager{
    int lastActionIndex;
    Map<Integer, Float>  betAmounts = new HashMap<>();

    @Override
    public GameState playRound(GameState gs) throws InvalidGameStateException, InvalidActionException {
        if (!GameState.Validate(gs)) {
            throw new InvalidGameStateException(gs);
        }
        dealHoleCards(gs);
        this.lastActionIndex = getNextActionIndex(gs, 0);
        betAmounts.clear();
        if (gs.getStreet().ordinal() < Street.SHOWDOWN.ordinal()) {
            gs.setCurrentBet(0);
        }
        int i = lastActionIndex;
        do {
            if (shouldRoundEnd(gs)) {
                break;
            }
            if (!gs.getFolded()[i]) {
                IPlayer player = gs.getPlayers()[i];
                Action a = player.decideAction(gs, i);
                updateGameState(gs, a, i);
            }
            i = (i + 1) % gs.getPlayers().length;
        } while (!shouldRoundEnd(gs) && i != lastActionIndex);
        if (shouldRoundEnd(gs)) {
            finishRound(gs);
        } else {
            moveToNextRound(gs);
        }
        return gs;
    }

    private void updateGameState(GameState gs, Action a, int index) throws InvalidActionException {
        if (a instanceof Fold) {
            playerFold(gs, a, index);
        } else if (a instanceof AllIn) {
            playerAllIn(gs, a, index);
        } else if (a instanceof Bet) {
            playerBet(gs, a, index);
        } else if (a instanceof Call) {
            playerCall(gs, a, index);
        }
    }

    private void playerFold(GameState gs, Action a, int index) throws InvalidActionException {
        gs.getFolded()[index] = true;
    }

    private void playerAllIn(GameState gs, Action a, int index) throws InvalidActionException {
        gs.getIsAllIn()[index] = true;
        float prevBet = betAmounts.containsKey(index) ? betAmounts.get(index) : 0;
        float additionalBet = gs.getBalance(index);
        float totalBet = prevBet + additionalBet;
        if (gs.getCurrentBet() < totalBet) {
            gs.setCurrentBet(totalBet);
            this.lastActionIndex = getNextActionIndex(gs, index);
        }
        putMoneyInPot(gs, additionalBet, index);
    }

    private void playerBet(GameState gs, Action a, int index) throws InvalidActionException {
        float prevBet = betAmounts.containsKey(index) ? betAmounts.get(index) : 0;
        float totalBet = ((Bet) a).getAmount();
        float additionalBet = totalBet - prevBet;
        if (additionalBet <= 0 || totalBet < gs.getCurrentBet()) {
            throw new InvalidActionException(gs, a, "New bet sizing is too small");
        }
        if (gs.getBalances()[index] < additionalBet) {
            throw new InvalidActionException(gs, a, "Bet amount is greater than player balance");
        }

        putMoneyInPot(gs, additionalBet, index);
        gs.setCurrentBet(totalBet);
        this.lastActionIndex = index;
    }

    private void playerCall(GameState gs, Action a, int index) throws InvalidActionException {
        float prevBet = betAmounts.containsKey(index) ? betAmounts.get(index) : 0;
        float totalCall = ((Call) a).getAmount();
        if (totalCall < gs.getCurrentBet()) {
            playerFold(gs, a, index);
            return;
        }

        float additionalCall = gs.getCurrentBet() - prevBet;
        if (gs.getBalances()[index] < additionalCall) {
            throw new InvalidActionException(gs, a, "Player balance is less than call amount");
        }
        putMoneyInPot(gs, additionalCall, index);
    }

    private void putMoneyInPot(GameState gs, float amount, int index) throws InvalidActionException {
        gs.getBalances()[index] -= amount;
        gs.setPot(gs.getPot() + amount);
        betAmounts.put(index, betAmounts.getOrDefault(index, 0f) + amount);
        for (int i = 0; i < gs.getPlayers().length; i++) {
            if (gs.getFolded()[i]) {
                continue;
            }
            gs.getMaxWinnings()[i] += Math.min(amount, gs.getBalance(i));
        }
    }

    private void dealHoleCards(GameState gs) {
        Card[] holeCards = gs.getHoleCards();
        for (int i = 0; i < holeCards.length; i++) {
            if (holeCards[i] != null) {
                continue;
            }
            holeCards[i] = gs.getDeck().deal();
        }
    }

    private int getFoldCount(GameState gs) {
        int foldCount = 0;
        for (boolean folded: gs.getFolded()) {
            if (folded) {
                foldCount++;
            }
        }
        return foldCount;
    }

    private int getNextActionIndex(GameState gs, int startIndex) {
        for (int i = 0; i < gs.getPlayers().length; i++) {
            int index = (startIndex + i) % gs.getPlayers().length;
            if (!gs.getFolded()[index] && !gs.getIsAllIn()[index]) {
                return index;
            }
        }
        return -1;
    }

    private boolean shouldRoundEnd(GameState gs) {
        int foldCount = getFoldCount(gs);
        if (foldCount >= (gs.getPlayers().length - 1)) {
            return true;
        }
        if (gs.getStreet() == Street.SHOWDOWN) {
            return true;
        }
        return false;
    }

    private void moveToNextRound(GameState gs) {
        Street nextStreet = gs.getStreet().getNext();
        gs.setStreet(nextStreet);
        Deck deck = gs.getDeck();
        switch(nextStreet) {
            case FLOP: {
                Card[] flop = gs.getFlop() != null ? gs.getFlop() : new Card[3];
                for (int i = 0; i < flop.length; i++) {
                    if (flop[i] != null) {
                        continue;
                    }
                    flop[i] = gs.getDeck().deal();
                }
                gs.setFlop(flop);
            }
            case TURN: {
                if (gs.getTurn() == null) {
                    gs.setTurn(deck.deal());
                }
                break;
            }
            case RIVER: {
                if (gs.getRiver() == null) {
                    gs.setRiver(deck.deal());
                }
                break;
            }
            default: {
                break;
            }
        }
    }

    private void finishRound(GameState gs) {
        if (!shouldRoundEnd(gs)) {
            System.err.println("Tried to finish round that should not be finished");
        }
        int winnerIndex = determineWinner(gs);
        gs.setWinnerIndex(winnerIndex);
        gs.getBalances()[winnerIndex] += gs.getPot();
        gs.setStreet(Street.ROUND_OVER);
    }

    private int determineWinner(GameState gs) {
        // Case where everyone folded but one
        if (getFoldCount(gs) >= gs.getPlayers().length - 1) {
            boolean[] folded = gs.getFolded();
            for (int i = 0; i < gs.getPlayers().length; i++) {
                if (!folded[i]) {
                    return i;
                }
            }
        }
        // Case where showdown
        FiveCardHand[] hands = new FiveCardHand[gs.getPlayers().length];
        Card[] communityCards = new Card[5];
        System.arraycopy(gs.getFlop(), 0, communityCards, 0, 3);
        communityCards[3] = gs.getTurn();
        communityCards[4] = gs.getRiver();

        for (int i = 0; i < gs.getPlayers().length; i++) {
            Card[] holeCards =  Arrays.copyOfRange(gs.getHoleCards(), 2*i, 2*(i+1));
            hands[i] = FiveCardHand.MakeBestHand(communityCards, holeCards);
        }

        // TODO add support for multiple winners
        return FiveCardHand.DetermineWinners(hands);
    }
}
