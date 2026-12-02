package nangorblast.engine;

public interface GameStateHandler {
    GameState getState();

    void handleKeyPressed(int keyCode, GameController controller);

    default void handleKeyReleased(int keyCode, GameController controller) {
    }
}
