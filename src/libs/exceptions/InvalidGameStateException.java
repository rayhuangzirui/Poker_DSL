package libs.exceptions;

import libs.GameState;

public class InvalidGameStateException extends Exception {
    GameState gs;
    String message;

    public InvalidGameStateException(GameState gs) {
        this(gs, "");
    }

    public InvalidGameStateException(GameState gs, String message) {
        this.gs = gs;
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
