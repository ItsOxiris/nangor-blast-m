package nangorblast.engine;

import java.awt.event.KeyEvent;

public class PauseStateHandler implements GameStateHandler {
    @Override
    public GameState getState() {
        return GameState.PAUSED;
    }

    @Override
    public void handleKeyPressed(int keyCode, GameController controller) {
        GameView view = controller.getView();
        switch (keyCode) {
            case KeyEvent.VK_ESCAPE, KeyEvent.VK_P -> controller.resumeGame();
            case KeyEvent.VK_UP, KeyEvent.VK_W -> view.movePauseSelection(-1);
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> view.movePauseSelection(1);
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> view.activatePauseSelection();
            default -> {
            }
        }
    }
}
