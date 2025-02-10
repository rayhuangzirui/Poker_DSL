package mock;

import libs.Action;
import libs.Fold;
import libs.GameState;
import player.IPlayer;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class PlayerMock implements IPlayer {
    Action action;
    Queue<Action> actions;

    public PlayerMock() {
        this.actions = new LinkedList<>();
    }

    @Override
    public Action decideAction(GameState gameState) {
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
}
