package gamemanager;

import libs.*;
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
        return this.gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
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
        rm.handBetAmounts.clear();
        gameState.getDeck().shuffle();
        while (gameState.getStreet() != Street.ROUND_OVER) {
            setGameState(rm.playRound(getGameState()));
        }
        this.nHands = this.nHands + 1;
        return getGameState();
    }

    @Override
    public GameState playGame() throws InvalidGameStateException, InvalidActionException {
        if (gameState == null) {
            throw new InvalidGameStateException(null, "GameState can not be null");
        }
        while (!shouldEndGame(getGameState())) {
            setGameState(prepareForNewHand(getGameState()));
            setGameState(this.playHand());
        }
        return getGameState();
    }

    private boolean shouldEndGame(GameState gs) {
        int nPlayersWithMoney = 0;
        for (float n : gs.getBalances()) {
            if (n > 0) {
                nPlayersWithMoney++;
            }
        }
        if ((maxPlayers > 0 && nPlayersWithMoney <= maxPlayers) || nPlayersWithMoney == 1) {
            return true;
        }
        if (maxHands > 0 && maxHands <= nHands) {
            return true;
        }
        return false;
    }

    private GameState prepareForNewHand(GameState gs) throws InvalidGameStateException {
        gs.setStreet(Street.PRE_FLOP);
        gs.setFolded(new boolean[gs.getFolded().length]);
        gs.setHoleCards(new Card[gs.getHoleCards().length]);
        gs.setFlop(new Card[3]);
        gs.setTurn(null);
        gs.setRiver(null);
        Deck d = new Deck();
        d.shuffle();
        gs.setDeck(d);

        gs.setCurrentBet(0);
        gs.setPot(0);

        gs.setIsAllIn(new boolean[gs.getIsAllIn().length]);

        return gs;
    }
}
