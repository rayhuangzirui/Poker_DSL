package roundmanager;

import libs.GameState;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;

public interface IRoundManager {

    public GameState playRound(GameState gameState) throws InvalidGameStateException, InvalidActionException;
}
