package reporter;

import libs.GameState;
import libs.Street;
import player.IPlayer;
import player.Player;

public class Reporter implements IReporter {
    @Override
    public String reportSimulateHand(GameState initialGameState, GameState[] simulatedGameStates) {
        if (simulatedGameStates == null || simulatedGameStates.length == 0) {
            return "No simulated hand results to report";
        }

        StringBuilder report = new StringBuilder();


        IPlayer[] players = initialGameState.getPlayers();

        // 1. win rate
        double[] winRates = computeAvgWinRates(simulatedGameStates);
        report.append("Win rate:\n");
        for (int i = 0; i < winRates.length; i++) {
            report.append(String.format("%s: %.2f\n", players[i].getName(), winRates[i]));
        }

        // 2. average gain/loss
        float[] avgGains = computeAvgGains(initialGameState, simulatedGameStates);
        report.append("\nAverage gain/loss:\n");
        for (int i = 0; i < avgGains.length; i++) {
            report.append(String.format("%s: %.2f\n", players[i].getName(), avgGains[i]));
        }

        // 3. fold rate
        double[] foldRates = computeAvgFoldRates(simulatedGameStates);
        report.append("\nFold rate:\n");
        for (int i = 0; i < foldRates.length; i++) {
            report.append(String.format("%s: %.2f\n", players[i].getName(), foldRates[i]));
        }

        // 4. showdown rate
        double[] showdownRates = computeAvgShowDownRates(simulatedGameStates);
        report.append("\nShowdown rate:\n");
        for (int i = 0; i < showdownRates.length; i++) {
            report.append(String.format("%s: %.2f\n", players[i].getName(), showdownRates[i]));
        }

        return report.toString();
    }

    @Override
    public String reportSimulateGame(GameState initialGameState, GameState[] simulatedGameStates) {
        if (simulatedGameStates == null || simulatedGameStates.length == 0) {
            return "No simulated game results to report";
        }

        return reportSimulateHand(initialGameState, simulatedGameStates);
    }

    /**
     * @return win rates [0, 1] for each player
     */
    private double[] computeAvgWinRates(GameState[] gs) {
        if (gs == null || gs.length == 0 || gs[0].getPlayers() == null) { return null; }

        int numPlayers = gs[0].getPlayers().length;
        double[] rv = new double[numPlayers];

        // explicitly set elements to 0.0
        for (int i = 0; i < rv.length; i++) {
            rv[i] = 0.0;
        }

        // iterate the results, for each result,
        // find winner's index, increment rv[index] to count the winning times
        for (GameState g: gs) {
            int winner = findWinnerIndex(g.getBalances());
            rv[winner]++;
        }

        // compute win rate by division:
        // #winnings / #total games
        for (int i = 0; i < rv.length; i++) {
            rv[i] = rv[i] / gs.length;
        }

        return rv;
    }

    /**
     *
     * @param balances
     * @return the index of the maximum balance, i.e. index of the winning Player
     */
    private int findWinnerIndex(float[] balances) {
        int index = 0;

        for (int i =  1; i < balances.length; i++) {
            if (balances[i] > balances[index]) {
                index = i;
            }
        }

        return index;
    }

    /**
     *
     * @return average gains for each player as an array
     */
    private float[] computeAvgGains(GameState initialGameState, GameState[] simulatedGameStates) {
        if (simulatedGameStates == null || simulatedGameStates.length == 0) { return null; }

        int numPlayers = simulatedGameStates[0].getPlayers().length;
        float[] rv = new float[numPlayers];

        // explicitly set elements to 0.0
        for (int i = 0; i < rv.length; i++) {
            rv[i] = 0;
        }

        // iterate through each result
        for (int i = 0; i < simulatedGameStates.length; i++) {
            for (int j = 0; j < numPlayers; j++) {
                // iterate through each player
                float gain = simulatedGameStates[i].getBalances()[j] - initialGameState.getBalances()[j];
                rv[j] += gain;
            }
        }

        // compute average gain by dividing #games
        int numGames = simulatedGameStates.length;
        for (int i = 0; i < rv.length; i++) {
            rv[i] /= numGames;
        }

        return rv;
    }

    /**
     *
     * @return average fold rates of each player as
     */
    private double[] computeAvgFoldRates(GameState[] simulatedGameStates) {
        if (simulatedGameStates == null || simulatedGameStates.length == 0) {
            return null;
        }

        int numPlayers = simulatedGameStates[0].getFolded().length;
        if (numPlayers == 0) return null;

        int[] foldCount = new int[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            for (GameState gameState : simulatedGameStates) {
                foldCount[i] += gameState.getFolded()[i] ? 1 : 0;
            }
        }

        int numGames = simulatedGameStates.length;
        double[] foldRates = new double[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            foldRates[i] = (double) foldCount[i] / numGames;
        }

        return foldRates;
    }

    private double[] computeAvgShowDownRates(GameState[] simulatedGameStates) {
        if (simulatedGameStates == null || simulatedGameStates.length == 0) {
            return null;
        }

        int numPlayers = simulatedGameStates[0].getFolded().length;
        if (numPlayers == 0) return null;

        int[] showdownCount = new int[numPlayers];

        for (GameState gameState : simulatedGameStates) {
            if (gameState.getStreet() != Street.SHOWDOWN && gameState.getStreet() != Street.ROUND_OVER) continue;

            // couont players who have not folded
            int playerOnTable = 0;
            for (Boolean folded : gameState.getFolded()) {
                playerOnTable += !folded ? 1 : 0;
            }

            // if only 0, or 1 player on table, no showdown
            if (playerOnTable < 2) continue;

            for (int i = 0; i < numPlayers; i++) {
                if (!gameState.getFolded()[i]) showdownCount[i]++; // add 1 if the player is not folded
            }
        }

        double[] showdownRates = new double[numPlayers];
        int numGames = simulatedGameStates.length;
        for (int i = 0; i < numPlayers; i++) {
            showdownRates[i] = (double) showdownCount[i] / numGames;
        }

        return showdownRates;
    }
}
