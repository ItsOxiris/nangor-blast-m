package nangorblast.engine;

import nangorblast.common.Direction;
import java.awt.event.KeyEvent;

public class PlayingStateHandler implements GameStateHandler {
    @Override
    public GameState getState() {
        return GameState.PLAYING;
    }

    @Override
    public void handleKeyPressed(int keyCode, GameController controller) {
        GameEngine engine = controller.getEngine();
        switch (keyCode) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> {
                engine.setDirectionHeld(Direction.UP, true);
                engine.submitCommand(Command.MOVE_UP);
            }
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> {
                engine.setDirectionHeld(Direction.DOWN, true);
                engine.submitCommand(Command.MOVE_DOWN);
            }
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> {
                engine.setDirectionHeld(Direction.LEFT, true);
                engine.submitCommand(Command.MOVE_LEFT);
            }
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> {
                engine.setDirectionHeld(Direction.RIGHT, true);
                engine.submitCommand(Command.MOVE_RIGHT);
            }
            case KeyEvent.VK_B, KeyEvent.VK_SPACE -> engine.submitCommand(Command.PLACE_BOMB);
            case KeyEvent.VK_E -> engine.submitCommand(Command.SWITCH_BOMB);
            case KeyEvent.VK_Q -> engine.submitCommand(Command.DETONATE);
            case KeyEvent.VK_ESCAPE, KeyEvent.VK_P -> controller.pauseGame();
            default -> {
            }
        }
    }

    @Override
    public void handleKeyReleased(int keyCode, GameController controller) {
        GameEngine engine = controller.getEngine();
        switch (keyCode) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> engine.setDirectionHeld(Direction.UP, false);
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> engine.setDirectionHeld(Direction.DOWN, false);
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> engine.setDirectionHeld(Direction.LEFT, false);
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> engine.setDirectionHeld(Direction.RIGHT, false);
            default -> {
            }
        }
    }
}
