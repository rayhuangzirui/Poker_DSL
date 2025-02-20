package evaluator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EvaluatorContext {
    private Map<String, Object> players = new HashMap<>();
//    private Map<String, GameInfo> games = new HashMap<>();
    private Map<String, Object> strategies = new HashMap<>();
    private GameManager gameManager;

    public EvaluatorContext(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public void addPlayer(String name, List<Attribute> attributes) {
        players.put(name, attributes);
    }

    public void createGame(String gameName, List<String> playerNames, List<Integer> balances) {
        gameManager.createGame(gameName, playerNames, balances);
    }

    public void addStrategy(String strategyName, Object strategy) {
        strategies.put(strategyName, strategy);
    }

    public void simulateGames(String gameName, int numGames, List<Condition> conditions) {
        // todo
    }

    public void simulateHands(String handName, int numHands) {
        // todo
    }

    public void generateReport(String gameName) {
        // todo
    }

    public void performAction(String actionName, int value, Object strategy) {
        // todo handle action
    }
}
