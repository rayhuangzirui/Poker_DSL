package player;

import ast.createPlayer.CreatePlayer;
import libs.*;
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

    // store the attribute, in lowercase
    @Override
    public void addAttribute(String key, int value) {
        attributes.put(key.toLowerCase(), value);
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    // return the value of the attribute, case-sensitive
    @Override
    public Integer getAttribute(String key) {
        return attributes.get(key);
    }

    @Override
    public Action decideAction(GameState gameState, int playerIndex) throws NoStrategyException {
        if (strategy == null) {
            throw new NoStrategyException("Strategy not assigned before being called");
        }

//        float currentBet = gameState.getCurrentBet();
//        float playerBalance = gameState.getBalance(playerIndex);
//        float potSize = gameState.getPot();
//        double random = Math.random();
//
//        if (playerBalance <= 0) {
//            // no money
//            return new Fold();
//        } else if (random < 0.3) {
//            // ~30% chance bet/raise
//            // calculate a reasonable bet amount rarnge, 1 and 50% of player's balance
//            int maxBet = (int) Math.min(playerBalance, currentBet + (int)(playerBalance * 0.5));
//            int minBet = (int) Math.max(currentBet + 1, playerBalance * 0.1f);
//
//            // if < minimum arise, either all in or call
//            if (maxBet <= currentBet || minBet >= maxBet) {
//                if (random < 0.15) {
//                    return new AllIn();
//                } else {
//                    return new Call(Math.min(currentBet, playerBalance));
//                }
//            }
//
//            // bet a random amount
//            float betAmount = minBet + (float)random * (maxBet - minBet);
//            return new Bet(betAmount);
//        } else if (random < 0.7) {
//            // ~40% to call
//            // don't call if bet is higher than 80% of balance
//            if (currentBet > playerBalance * 0.8 && random < 0.5) {
//                if (random < 0.4) {
//                    return new AllIn();
//                } else {
//                    return new Fold();
//                }
//            } else {
//                return new Call(Math.min(currentBet, playerBalance));
//            }
//        } else {
//            // 30% fold
//            // bet if there's no bet
//            if (currentBet == 0) {
//                return new Call(0);
//            } else {
//                return new Fold();
//            }
//        }

        // TODO: fix the decideAction randomization logic
        return strategy.decideAction(gameState, this, playerIndex);
    }
}
