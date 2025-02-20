package gamemanager;

import libs.GameState;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;

public interface IGameManager {

    public GameState playHand() throws InvalidGameStateException, InvalidActionException;

    public GameState playGame() throws InvalidGameStateException, InvalidActionException;
}
