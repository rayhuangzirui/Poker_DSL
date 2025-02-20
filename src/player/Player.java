package player;

import ast.createPlayer.CreatePlayer;
import libs.Action;
import libs.GameState;
import libs.exceptions.NoStrategyException;
import strategy.IStrategy;
import visitor.PlayerVisitor;

import java.util.HashMap;
import java.util.List;

public class Player implements IPlayer {
    public IStrategy strategy = null;
    public HashMap<String, Integer> attributes = new HashMap<>();
    public String name = null;

    public Player (CreatePlayer ast) {
        PlayerVisitor visitor = new PlayerVisitor();
        visitor.visit(ast, this);
    }

    @Override
    public void assignStrategy(IStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public void addAttribute(String key, int value) {
        attributes.put(key, value);
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getAttribute(String key) {
        return attributes.get(key);
    }

    @Override
    public Action decideAction(GameState gameState, List<IStrategy>referencedStrategies) throws NoStrategyException {
        if (strategy == null) {
            throw new NoStrategyException("Strategy not assigned before being called");
        }


        return strategy.decideAction(gameState, this, referencedStrategies);

    }
}
