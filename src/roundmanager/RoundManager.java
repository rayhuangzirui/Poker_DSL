package roundmanager;

import libs.*;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import player.IPlayer;

import java.util.*;

public class RoundManager implements IRoundManager{
    int lastActionIndex;
    Map<Integer, Float> roundBetAmounts = new HashMap<>();
    public Map<Integer, Float> handBetAmounts = new HashMap<>();

    @Override
    public GameState playRound(GameState gs) throws InvalidGameStateException, InvalidActionException {
        if (!GameState.Validate(gs)) {
            throw new InvalidGameStateException(gs);
        }
        dealHoleCards(gs);
        this.lastActionIndex = getNextActionIndex(gs, 0);
        roundBetAmounts.clear();
        if (gs.getStreet().ordinal() < Street.SHOWDOWN.ordinal()) {
            gs.setCurrentBet(0);
        }
        int i = lastActionIndex;
        do {
            if (shouldRoundEnd(gs) || i < 0) {
                break;
            }
            if (!gs.getFolded()[i] && !gs.getIsAllIn()[i]) {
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
        float prevBet = roundBetAmounts.containsKey(index) ? roundBetAmounts.get(index) : 0;
        float additionalBet = gs.getBalance(index);
        float totalBet = prevBet + additionalBet;
        if (gs.getCurrentBet() < totalBet) {
            gs.setCurrentBet(totalBet);
            this.lastActionIndex = index;
        }
        putMoneyInPot(gs, additionalBet, index);
    }

    private void playerBet(GameState gs, Action a, int index) throws InvalidActionException {
        float prevBet = roundBetAmounts.containsKey(index) ? roundBetAmounts.get(index) : 0;
        float totalBet = ((Bet) a).getAmount();
        float additionalBet = totalBet - prevBet;
        if (additionalBet <= 0 || totalBet < gs.getCurrentBet()) {
            throw new InvalidActionException(gs, a, "New bet sizing is too small");
        }
        if (gs.getBalances()[index] < additionalBet) {
            throw new InvalidActionException(gs, a, "Bet amount is greater than player balance");
        }
        if (additionalBet == gs.getBalance(index)) {
            playerAllIn(gs, a, index);
        } else {
            putMoneyInPot(gs, additionalBet, index);
            gs.setCurrentBet(totalBet);
            this.lastActionIndex = index;
        }
    }

    private void playerCall(GameState gs, Action a, int index) throws InvalidActionException {
        float prevBet = roundBetAmounts.containsKey(index) ? roundBetAmounts.get(index) : 0;
        float totalCall = ((Call) a).getAmount();
        if (totalCall < gs.getCurrentBet()) {
            playerFold(gs, a, index);
            return;
        }

        float additionalCall = gs.getCurrentBet() - prevBet;
        if (gs.getBalance(index) < additionalCall) {
            playerFold(gs, a, index);
            return;
//            throw new InvalidActionException(gs, a, "Player balance is less than call amount");
        }
        putMoneyInPot(gs, additionalCall, index);
    }

    private void putMoneyInPot(GameState gs, float amount, int index) throws InvalidActionException {
        if (amount == 0) {
            return;
        }
        gs.getBalances()[index] -= amount;
        gs.setPot(gs.getPot() + amount);
        float totalBet = roundBetAmounts.getOrDefault(index, 0f) + amount;
        roundBetAmounts.put(index, totalBet);
        handBetAmounts.put(index, handBetAmounts.getOrDefault(index, 0f) + amount);
        if (gs.getBalances()[index] == 0) {
            gs.getIsAllIn()[index] = true;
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

    private void finishRound(GameState gs) throws InvalidGameStateException {
        if (!shouldRoundEnd(gs)) {
            System.err.println("Tried to finish round that should not be finished");
        }
        gs.setStreet(Street.ROUND_OVER);

        // Case where everyone folded but one
        if (getFoldCount(gs) >= gs.getPlayers().length - 1) {
            boolean[] folded = gs.getFolded();
            for (int i = 0; i < gs.getPlayers().length; i++) {
                if (!folded[i]) {
                    gs.getBalances()[i] += gs.getPot();
                    gs.setWinnerIndex(i);
                    return;
                }
            }
        }

        // Otherwise do showdown
        float potRemaining = gs.getPot();
        float[] maxWinnings = new float[gs.getPlayers().length];
        for (int  i = 0; i < maxWinnings.length; i++) {
            for (int j = 0; j < maxWinnings.length; j++) {
                maxWinnings[i] += Math.max(
                        handBetAmounts.getOrDefault(i, 0f),
                        handBetAmounts.getOrDefault(j, 0f));
            }
        }

        while (potRemaining > 0) {
            float contestedAmount = findSmallestPositive(maxWinnings);
            // MATTHEW I don't know how to solve this problem
            if (contestedAmount > potRemaining) {
                contestedAmount = potRemaining;
            }
            if (contestedAmount <= 0 ) {
                break;
            }
            if (contestedAmount < 0 || contestedAmount > potRemaining) {
                throw new InvalidGameStateException(gs, "MaxWinnings is invalid");
            }

            boolean[] eligiblePlayers = new boolean[gs.getPlayers().length];
            for (int i = 0; i < eligiblePlayers.length; i++) {
//                eligiblePlayers[i] = contestedAmount <= winnableAmount[i] && !gs.getFolded()[i];
                eligiblePlayers[i] = !gs.getFolded()[i];
            }

            Set<Integer> winnerIndexes = determineWinner(gs, eligiblePlayers);
            float winAmount = contestedAmount / winnerIndexes.size();
            for (int winnerIndex : winnerIndexes) {
                gs.setWinnerIndex(winnerIndex);
                gs.getBalances()[winnerIndex] += winAmount;
            }

            for (int i = 0; i < maxWinnings.length; i++) {
                maxWinnings[i] -= contestedAmount;
            }
            potRemaining -= contestedAmount;
        }
    }

    private Set<Integer> determineWinner(GameState gs, boolean[] eligiblePlayers) {
        FiveCardHand[] hands = new FiveCardHand[gs.getPlayers().length];
        Card[] communityCards = new Card[5];
        System.arraycopy(gs.getFlop(), 0, communityCards, 0, 3);
        communityCards[3] = gs.getTurn();
        communityCards[4] = gs.getRiver();

        for (int i = 0; i < gs.getPlayers().length; i++) {
            if (!eligiblePlayers[i]) {
                hands[i] = null;
                continue;
            }
            Card[] holeCards =  Arrays.copyOfRange(gs.getHoleCards(), 2*i, 2*(i+1));
            hands[i] = FiveCardHand.MakeBestHand(communityCards, holeCards);
        }

        return FiveCardHand.DetermineWinners(hands);
    }

    private float findSmallestPositive(float[] arr) {
        boolean valFound = false;
        float minValue = Float.MAX_VALUE;

        for (float v : arr) {
            if (v > 0 && v < minValue) {
                minValue = v;
                valFound = true;
            }
        }

        if (!valFound) {
            return -1;
        }
        return minValue;
    }
}
