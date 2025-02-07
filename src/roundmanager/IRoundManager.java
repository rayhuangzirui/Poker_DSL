package roundmanager;

import libs.GameState;
import libs.exceptions.InvalidGameStateException;

public interface IRoundManager {

    public GameState playRound(GameState gameState) throws InvalidGameStateException;
}
