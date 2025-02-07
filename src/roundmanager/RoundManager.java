package roundmanager;

import libs.Action;
import libs.Fold;
import libs.GameState;
import libs.exceptions.InvalidGameStateException;
import player.IPlayer;

public class RoundManager implements IRoundManager{
    @Override
    public GameState playRound(GameState gameState) throws InvalidGameStateException {
        if (!GameState.Validate(gameState)) {
            throw new InvalidGameStateException();
        }
        for (int i = 0; i < gameState.getPlayers().length; i++) {
            IPlayer player = gameState.getPlayers()[i];
            Action a = player.decideAction(gameState);
            updateGameState(gameState, a, i);
        }
        gameState.setBalances(new float[]{1, 2});
        gameState.setStreet(gameState.getStreet().getNext());
        return gameState;
    }

    private void updateGameState(GameState gs, Action a, int index) {
        if (a instanceof Fold) {
            boolean[] folded = gs.getFolded();
            folded[index] = true;
            gs.setFolded(folded);
        }
    }
}
