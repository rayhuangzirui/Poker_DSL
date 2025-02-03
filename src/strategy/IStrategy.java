package strategy;

import libs.Action;
import libs.GameState;

public interface IStrategy {
    public Action decideAction(GameState gm);
}
