package player;

import ast.createPlayer.CreatePlayer;
import libs.Action;
import libs.GameState;
import libs.exceptions.NoStrategyException;
import strategy.IStrategy;

import java.util.HashMap;

public class Player implements IPlayer {
    IStrategy strategy = null;
    HashMap<String, Object> attributes = new HashMap<>();
    String name = null;

    @Override
    public void assignStrategy(IStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public void addAttribute(String key, Object value) {
        attributes.put(key, value);
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public Action decideAction(GameState gameState) throws NoStrategyException {
        if (strategy == null) {
            throw new NoStrategyException("Strategy not assigned before being called");
        }

        return strategy.decideAction(gameState, attributes);
    }
}
