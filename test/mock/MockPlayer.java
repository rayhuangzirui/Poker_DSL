package mock;

import libs.Action;
import libs.Fold;
import libs.GameState;
import player.IPlayer;

public class MockPlayer implements IPlayer {
    @Override
    public Action decideAction(GameState gameState) {
        return new Fold();
    }
}
