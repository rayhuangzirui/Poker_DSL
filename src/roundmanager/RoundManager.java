package roundmanager;

import libs.Action;
import libs.Fold;
import libs.GameState;
import libs.Street;
import libs.exceptions.InvalidGameStateException;
import player.IPlayer;

import java.util.Arrays;

public class RoundManager implements IRoundManager{
    @Override
    public GameState playRound(GameState gs) throws InvalidGameStateException {
        if (!GameState.Validate(gs)) {
            throw new InvalidGameStateException();
        }
        for (int i = 0; i < gs.getPlayers().length; i++) {
            IPlayer player = gs.getPlayers()[i];
            Action a = player.decideAction(gs);
            updateGameState(gs, a, i);
        }
        gs.setStreet(isAllFolded(gs) ? Street.ROUND_OVER : gs.getStreet().getNext());
        return gs;
    }

    private void updateGameState(GameState gs, Action a, int index) {
        if (a instanceof Fold) {
            gs.getFolded()[index] = true;
        }
    }

    private boolean isAllFolded(GameState gs) {
        for (boolean folded: gs.getFolded()) {
            if (!folded) {
                return false;
            }
        }
        return true;
    }
}
