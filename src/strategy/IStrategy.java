package strategy;

import libs.Action;
import libs.GameState;

public interface IStrategy {
    Action decideAction(GameState gm);
}
