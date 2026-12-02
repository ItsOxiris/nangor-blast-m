package nangorblast.engine;

public interface GameView {
    void showMenu();

    void showHowToPlay();

    boolean isHowToPlayVisible();

    void showMapError(String message);

    void showGame();

    void showPauseOverlay(boolean visible);

    void showGameOver(GameState outcome);

    void requestBoardRepaint();

    void moveMenuSelection(int delta);

    void activateMenuSelection();

    void movePauseSelection(int delta);

    void activatePauseSelection();

    void moveGameOverSelection(int delta);

    void activateGameOverSelection();

    void closeWindow();
}
