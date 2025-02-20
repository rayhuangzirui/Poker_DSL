package gamemanager;

import libs.GameState;
import libs.Street;
import libs.exceptions.InvalidActionException;
import libs.exceptions.InvalidGameStateException;
import roundmanager.RoundManager;

public class GameManager implements IGameManager {
    GameState gameState;
    RoundManager rm;
    int maxPlayers;
    int maxHands;
    int nHands;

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
        this.nHands = 0;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public int getMaxHands() {
        return maxHands;
    }

    public void setMaxHands(int maxHands) {
        this.maxHands = maxHands;
    }

    @Override
    public GameState playHand() throws InvalidGameStateException, InvalidActionException {
        if (gameState == null) {
            throw new InvalidGameStateException(null, "GameState can not be null");
        }
        while (gameState.getStreet() != Street.ROUND_OVER) {
            setGameState(rm.playRound(getGameState()));
        }
        nHands++;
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
        int nPlayersWithMoney = 0;
        for (float n :getGameState().getBalances()) {
            if (n > 0) {
                nPlayersWithMoney++;
            }
        }
        if (maxPlayers <= nPlayersWithMoney || nPlayersWithMoney == 1) {
            return true;
        }
        if (maxHands <= nHands) {
            return true;
        }
        return false;
    }
}
