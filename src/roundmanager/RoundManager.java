package roundmanager;

import libs.*;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import player.IPlayer;

public class RoundManager implements IRoundManager{
    int lastActionIndex;

    @Override
    public GameState playRound(GameState gs) throws InvalidGameStateException, InvalidActionException {
        if (!GameState.Validate(gs)) {
            throw new InvalidGameStateException(gs);
        }
        this.lastActionIndex = getFirstActionIndex(gs);
        int i = 0;
        do {
            if (gs.getFolded()[i]) {
                continue;
            }
            IPlayer player = gs.getPlayers()[i];
            Action a = player.decideAction(gs);
            updateGameState(gs, a, i);
            i = (i + 1) % gs.getPlayers().length;
        } while (!shouldRoundEnd(gs) && i != lastActionIndex);
        if (shouldRoundEnd(gs)) {
            finishRound(gs);
        } else {
            gs.setStreet(gs.getStreet().getNext());
            gs.setPlayerTurn(0);
        }
        return gs;
    }

    private void updateGameState(GameState gs, Action a, int index) throws InvalidActionException {
        gs.setPlayerTurn(index);
        if (a instanceof Fold) {
            gs.getFolded()[index] = true;
        } else if (a instanceof Bet) {
            float amount = ((Bet) a).getAmount();
            if (amount > gs.getBalances()[index]) {
                throw new InvalidActionException(gs, a, "Bet amount is greater than player balance");
            }
            gs.getBalances()[index] -= amount;
            gs.setPot(gs.getPot() + amount);
            gs.setCurrentBet(amount);
            this.lastActionIndex = index;
        } else if (a instanceof Call) {
            float callAmount = ((Call) a).getAmount();
            if (callAmount < gs.getCurrentBet()) {
                gs.getFolded()[index] = true;
            } else if (gs.getBalances()[index] < gs.getCurrentBet()) {
                throw new InvalidActionException(gs, a, "Call amount is greater than player balance");
            } else {
                gs.getBalances()[index] -= gs.getCurrentBet();
                gs.setPot(gs.getPot() + gs.getCurrentBet());
            }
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

    private int getFirstActionIndex(GameState gs) throws InvalidGameStateException {
        for (int i = 0; i < gs.getPlayers().length; i++) {
            if (!gs.getFolded()[i]) {
                return i;
            }
        }
        throw new InvalidGameStateException(gs, "All players are folded");
    }

    private boolean shouldRoundEnd(GameState gs) {
        int foldCount = getFoldCount(gs);
        return foldCount >= (gs.getPlayers().length - 1);
    }

    private void finishRound(GameState gs) {
        if (!shouldRoundEnd(gs)) {
            System.err.println("Tried to finish round that should not be finished");
        }
        int winnerIndex = determineWinner(gs);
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
        return 0;
    }
}
