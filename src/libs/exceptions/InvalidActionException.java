package libs.exceptions;

import libs.Action;
import libs.GameState;

public class InvalidActionException extends Exception {
    GameState gs;
    Action a;
    String message;

    public InvalidActionException(GameState gs, Action a) {
        this(gs, a, "");
    }

    public InvalidActionException(GameState gs, Action a, String message) {
        this.gs = gs;
        this.a = a;
        this.message = message;
    }
}
