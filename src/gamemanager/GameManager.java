package gamemanager;

import libs.GameState;
import libs.Street;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import roundmanager.RoundManager;

public class GameManager implements IGameManager {
    GameState gameState;
    RoundManager rm;

    public GameManager() {
        this.rm = new RoundManager();
    }

    public GameManager(GameState gameState) {
        this.gameState = gameState;
        this.rm = new RoundManager();
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public GameState playHand() throws InvalidGameStateException, InvalidActionException {
        if (gameState == null) {
            throw new InvalidGameStateException(null, "GameState can not be null");
        }
        while (gameState.getStreet() != Street.ROUND_OVER) {
            setGameState(rm.playRound(getGameState()));
        }
        return getGameState();
    }

    @Override
    public GameState playGame() throws InvalidGameStateException, InvalidActionException {
        if (gameState == null) {
            throw new InvalidGameStateException(null, "GameState can not be null");
        }
        while (!shouldEndGame()) {
            setGameState(this.playHand());
        }
        return getGameState();
    }

    private boolean shouldEndGame() {
        return Math.random() < 0.5;
    }
}
