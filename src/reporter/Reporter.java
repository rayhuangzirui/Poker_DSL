package reporter;

import libs.GameState;

public class Reporter implements IReporter {
    @Override
    public String reportSimulateHand(GameState[] simulatedResults) {
        if (simulatedResults == null || simulatedResults.length == 0) {
            return "No simulated hand results to report";
        }

        return "Not Implemented";
    }

    @Override
    public String reportSimulateGame(GameState[] simulatedGames) {
        if (simulatedGames == null || simulatedGames.length == 0) {
            return "No simulated game results to report";
        }

        return "Not Implemented";
    }

    /**
     * @return win rates [0, 1] for each player
     */
    private double[] computeAvgWinRates(GameState[] gs) {
        if (gs == null || gs.length == 0) { return null; }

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
    private float[] computeAvgGains(GameState[] gs) {
        if (gs == null || gs.length == 0) { return null; }

        int numPlayers = gs[0].getPlayers().length;
        float[] rv = new float[numPlayers];

        // explicitly set elements to 0.0
        for (int i = 0; i < rv.length; i++) {
            rv[i] = 0;
        }

        // iterate through each result
        for (int i = 0; i < gs.length; i++) {
            for (int j = 0; j < numPlayers; j++) {
                // iterate through each player
                float gain = gs[i].getBalances()[j] - gs[i].getInitialBalances()[j];
                rv[j] += gain;
            }
        }

        // compute average gain by dividing #games
        int numGames = gs.length;
        for (int i = 0; i < rv.length; i++) {
            rv[i] /= numGames;
        }

        return rv;
    }

    /**
     *
     * @return average fold rates of each player as
     */
    private double[] computeAvgFoldRates(GameState gs) {
        return null;
    }

    private double[] computeAvgShowDownRates(GameState gs) {
        return null;
    }
}
