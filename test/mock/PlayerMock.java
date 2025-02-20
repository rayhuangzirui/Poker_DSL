package mock;

import libs.Action;
import libs.Fold;
import libs.GameState;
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
    public int getAttribute(String key) {
        return 0;
    }

    @Override
    public Action decideAction(GameState gameState, List<IStrategy> referencedStrategies) {
        if (loopActions != null) {
            Action a = loopActions[loopIndex];
            loopIndex = (loopIndex + 1)  % loopActions.length;
            return a;
        }
        if (!actions.isEmpty()) {
            return actions.poll();
        }
        if (action != null) {
            return action;
        }
        return new Fold();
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
