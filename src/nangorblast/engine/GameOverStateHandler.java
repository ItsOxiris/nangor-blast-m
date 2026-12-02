package nangorblast.engine;

import java.awt.event.KeyEvent;

public class GameOverStateHandler implements GameStateHandler {
    private final GameState outcome;

    public GameOverStateHandler(GameState outcome) {
        this.outcome = outcome;
    }

    @Override
    public GameState getState() {
        return outcome;
    }

    @Override
    public void handleKeyPressed(int keyCode, GameController controller) {
        GameView view = controller.getView();
        switch (keyCode) {
            case KeyEvent.VK_UP, KeyEvent.VK_W, KeyEvent.VK_LEFT, KeyEvent.VK_A -> view.moveGameOverSelection(-1);
            case KeyEvent.VK_DOWN, KeyEvent.VK_S, KeyEvent.VK_RIGHT, KeyEvent.VK_D -> view.moveGameOverSelection(1);
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> view.activateGameOverSelection();
            case KeyEvent.VK_ESCAPE -> controller.returnToMenu();
            default -> {
            }
        }
    }
}
