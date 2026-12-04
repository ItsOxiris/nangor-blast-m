package nangorblast.engine;

import java.awt.event.KeyEvent;

public class MenuStateHandler implements GameStateHandler {
    @Override
    public GameState getState() {
        return GameState.MENU;
    }

    @Override
    public void handleKeyPressed(int keyCode, GameController controller) {
        GameView view = controller.getView();
        if (view.isHowToPlayVisible()) {
            if (keyCode == KeyEvent.VK_ESCAPE || keyCode == KeyEvent.VK_ENTER
                    || keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_BACK_SPACE) {
                controller.openMenu();
            }
            return;
        }
        switch (keyCode) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> view.moveMenuSelection(-1);
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> view.moveMenuSelection(1);
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> view.activateMenuSelection();
            default -> {
            }
        }
    }
}
