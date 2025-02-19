package reporter;

import libs.GameState;

public interface IReporter {
    /**
     * @param simulatedGameStates: array of simulated results of a hand, produced by Round Manager
     * @return formatted String containing:
     * Player average win rate
     * Player average gain/loss
     * Player average fold rates
     * Player average showdown rate
     */
    String reportSimulateHand(GameState initialGameState, GameState[] simulatedGameStates);

    /**
     * @param simulatedGameStates: array of simulated results of a complete game, produced by Game Manager
     * @return formatted String containing:
     * Player average win rate
     * Player average gain/loss
     * Player average fold rates
     * Player average showdown rate
     */
    String reportSimulateGame(GameState initialGameState, GameState[] simulatedGameStates);
}
