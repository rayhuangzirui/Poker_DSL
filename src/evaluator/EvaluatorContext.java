package evaluator;

import ast.simulateGames.EndCondition;
import gamemanager.GameManager;
import libs.GameState;
import libs.GameStateBuilder;
import player.IPlayer;
import reporter.IReporter;
import strategy.IStrategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EvaluatorContext {
    private Map<String, IPlayer> players = new HashMap<>();
    public static Map<String, IStrategy> strategies = new HashMap<>();
    private Map<String, GameState> games = new HashMap<>();
    private Map<String, List<GameState>> simulationResults = new HashMap<>();
    private Map<String, GameState> handStates = new HashMap<>();
    private Map<String, List<GameState>> simulationHands = new HashMap<>();



    // add a player using the player's name as the key.
    public void addPlayer(IPlayer player) {
        players.put(player.getName(), player);
    }

    // get a player by name.
    public IPlayer getPlayer(String name) {
        return players.get(name);
    }

    public void addStrategy(String name, IStrategy strategy) {
        strategies.put(name, strategy);
    }

    // get strat
    public IStrategy getStrategy(String name) {
        return strategies.get(name);
    }

    // game create
    public void createGame(String gameName, List<String> playerNames, List<Integer> balances) {
        // use builder
        GameStateBuilder builder = new GameStateBuilder();
        IPlayer[] gamePlayers = new IPlayer[playerNames.size()];
        float[] gameBalances = new float[balances.size()];
        for (int i = 0; i < playerNames.size(); i++) {
            IPlayer p = players.get(playerNames.get(i));
            // if player not found
            if (p == null) {
                throw new RuntimeException("Player " + playerNames.get(i) + " not found.");
            }
            gamePlayers[i] = p;
            gameBalances[i] = balances.get(i);
        }
        // set the necessary fields using the builder.
        builder.setPlayers(gamePlayers);
        builder.setBalances(gameBalances);
        // hole cards, folded, street
        try {
            GameState currentGameState = builder.build();
            games.put(gameName, currentGameState);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create game state: " + e.getMessage(), e);
        }
    }

    public GameState getGameState(String gameName) {
        return games.get(gameName);
    }
    // hole cards, community cards (flop,turn, river), sb, bb

    private void applyEndConditions(GameManager gameManager, List<EndCondition> conditions) {
        if (conditions == null){
            return;
        }
        for (EndCondition endCondition : conditions) {
            String conditionName = endCondition.getName().toLowerCase().replaceAll("\\s+", "");
            if (conditionName.contains("maxhands")) {
                gameManager.setMaxHands(endCondition.getValue());
            } else if (conditionName.contains("maxplayers")) {
                gameManager.setMaxPlayers(endCondition.getValue());
            }
        }
    }

    public void simulateGames(String gameName, int numGames, List<EndCondition> conditions) {
        GameState initialGame = games.get(gameName);
        if (initialGame == null) {
            throw new RuntimeException("Game " + gameName + " not gfound");
        }
        List<GameState> endingGameStates = new ArrayList<>();
        for (int i = 0; i < numGames; i++) {
            GameState clonedGame = initialGame.clone();
            GameManager gameManager = new GameManager(clonedGame);
            applyEndConditions(gameManager, conditions);
            try {
                GameState finalState = gameManager.playGame();
                endingGameStates.add(finalState);
            } catch (Exception e) {
                throw new RuntimeException("Failed to play game: " + e.getMessage());
            }
        }
        simulationResults.put(gameName, endingGameStates);
    }

    public void addHandState(String handName, GameState handState) {
        handStates.put(handName, handState);
    }

    public void simulateHands(String handName, int numHands) {
        GameState initialHand = handStates.get(handName);
        if (initialHand == null) {
            throw new RuntimeException("Hand state " + handName + " not found.");
        }

        List<GameState> endingHandStates = new ArrayList<>();

        // For each simulation run:
        for (int i = 0; i < numHands; i++) {
            // clone the initial hand state to get a fresh copy.
            GameState clonedHand = initialHand.clone();
            // create a new GameManager with the cloned hand state.
            GameManager gameManager = new GameManager(clonedHand);
            try {
                // simulate playing the hand.
                GameState finalState = gameManager.playHand();
                endingHandStates.add(finalState);
            } catch (Exception e) {
                throw new RuntimeException("Failed to simulate hand: " + e.getMessage());
            }
        }
        simulationHands.put(handName, endingHandStates);
    }

    public void generateReport(String name, IReporter reporter) {
        GameState initialState;
        GameState[] simulatedStatesArray;

        if (handStates.containsKey(name)) { // Reporting a simulated hand
            initialState = handStates.get(name);
            List<GameState> simulatedHands = simulationHands.get(name);
            if (simulatedHands == null || simulatedHands.isEmpty()) {
                System.out.println("No simulated hand results for: " + name);
                return;
            }
            simulatedStatesArray = simulatedHands.toArray(new GameState[0]);
            System.out.println("Reporting results for hand: "  + name + "\n");
            System.out.println(reporter.reportSimulateHand(initialState, simulatedStatesArray));

        } else if (games.containsKey(name)) { // Reporting a simulated game
            initialState = games.get(name);
            List<GameState> simulatedGames = simulationResults.get(name);
            if (simulatedGames == null || simulatedGames.isEmpty()) {
                System.out.println("No simulated game results for: " + name);
                return;
            }
            simulatedStatesArray = simulatedGames.toArray(new GameState[0]);
            System.out.println("Reporting results for game: "  + name + "\n");
            System.out.println(reporter.reportSimulateGame(initialState, simulatedStatesArray));

        } else {
            System.out.println("No matching hand or game found for report: " + name);
        }
    }
}
