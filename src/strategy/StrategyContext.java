package strategy;

import libs.GameState;
import player.Player;

public class StrategyContext {
    public GameState gameState;
    public Player player;

    public StrategyContext(GameState gameState, Player player) {
        this.gameState = gameState;
        this.player = player;
    }
}
