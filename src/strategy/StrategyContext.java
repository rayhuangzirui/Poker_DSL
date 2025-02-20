package strategy;

import libs.GameState;
import player.Player;

import java.util.List;

public class StrategyContext {
    public GameState gameState;
    public Player player;
    public List<IStrategy> referencedStrategies;

    public StrategyContext(GameState gameState, Player player, List<IStrategy> referencedStrategies) {
        this.gameState = gameState;
        this.player = player;
        this.referencedStrategies = referencedStrategies;
    }
}
