package mock;

import libs.*;
import libs.exceptions.NoStrategyException;
import player.IPlayer;
import strategy.IStrategy;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class PlayerMock implements IPlayer {
    Action action;
    Queue<Action> actions;
    Action[] loopActions;
    int loopIndex;

    public PlayerMock() {
        this.actions = new LinkedList<>();
    }

    @Override
    public void assignStrategy(IStrategy strategy) {
        // do nothing
    }

    @Override
    public void addAttribute(String key, int value) {
        // do nothing
    }

    @Override
    public void setName(String name) {
        // do nothing
    }

    @Override
    public String getName() {
        return "PlayerMock";
    }

    @Override
    public Integer getAttribute(String key) {
        return 0;
    }

    @Override
    public Action decideAction(GameState gameState, int playerIndex) {
        Action a = new Fold();
        float balance = gameState.getBalance(playerIndex);
        if (loopActions != null) {
            a = loopActions[loopIndex];
            loopIndex = (loopIndex + 1)  % loopActions.length;
        } else if (!actions.isEmpty()) {
            a = actions.poll();
        } else if (action != null) {
            a = action;
        }
        if (balance == 0) {
            a = new Fold();
        }
        if (a instanceof Bet && ((Bet) a).getAmount() < gameState.getCurrentBet()) {
            a = new Fold();
        }
        return a;
    }

    public void setAction(Action action) {
        this.action = action;
    }

    public void pushActions(Action[] actions) {
        this.actions.addAll(List.of(actions));
    }

    public void setLoopActions(Action[] loopActions) {
        this.loopActions = loopActions;
    }
}
