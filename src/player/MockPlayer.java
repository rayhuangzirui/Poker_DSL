package player;

import libs.Action;
import libs.Fold;
import libs.GameState;

public class MockPlayer implements IPlayer {
    @Override
    public Action decideAction(GameState gameState) {
        return new Fold();
    }
}
