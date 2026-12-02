package nangorblast.engine;

import nangorblast.map.InvalidMapException;
import nangorblast.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameController {
    private static final Logger LOG = LoggerFactory.getLogger(GameController.class);

    private final Game game = new Game();
    private final GameInitializer initializer = new GameInitializer();
    private final GameEngine engine = new GameEngine();
    private final String mapPath;
    private GameView view;
    private volatile GameStateHandler currentHandler = new MenuStateHandler();

    public GameController(String mapPath) {
        this.mapPath = mapPath;
    }

    public void attachView(GameView view) {
        this.view = view;
        openMenu();
    }

    public Game getGame() {
        return game;
    }

    public GameEngine getEngine() {
        return engine;
    }

    public GameView getView() {
        return view;
    }

    public synchronized void openMenu() {
        engine.stop();
        game.setGameState(GameState.MENU);
        currentHandler = new MenuStateHandler();
        view.showMenu();
    }

    public synchronized void openHowToPlay() {
        game.setGameState(GameState.MENU);
        currentHandler = new MenuStateHandler();
        view.showHowToPlay();
    }

    public synchronized void startNewGame() {
        engine.stop();
        try {
            initializer.initialize(game, mapPath);
            currentHandler = new PlayingStateHandler();
            view.showMapError(null);
            view.showPauseOverlay(false);
            view.showGame();
            engine.start(game, view::requestBoardRepaint, this::handleGameOver);
        } catch (InvalidMapException e) {
            LOG.warn("Map validation failed: {}", e.getMessage());
            game.setGameState(GameState.MENU);
            currentHandler = new MenuStateHandler();
            view.showMenu();
            view.showMapError(e.getMessage());
        }
    }

    public synchronized void restartGame() {
        engine.stop();
        initializer.restart(game);
        currentHandler = new PlayingStateHandler();
        view.showPauseOverlay(false);
        view.showGame();
        engine.start(game, view::requestBoardRepaint, this::handleGameOver);
    }

    public synchronized void pauseGame() {
        if (game.getGameState() != GameState.PLAYING) {
            return;
        }
        engine.pause();
        game.setGameState(GameState.PAUSED);
        currentHandler = new PauseStateHandler();
        view.showPauseOverlay(true);
    }

    public synchronized void resumeGame() {
        if (game.getGameState() != GameState.PAUSED) {
            return;
        }
        game.setGameState(GameState.PLAYING);
        currentHandler = new PlayingStateHandler();
        view.showPauseOverlay(false);
        engine.resume();
    }

    public synchronized void returnToMenu() {
        openMenu();
    }

    public synchronized void exitGame() {
        engine.stop();
        view.closeWindow();
    }

    private synchronized void handleGameOver(GameState outcome) {
        engine.stop();
        game.setGameState(outcome);
        Player player = game.getPlayer();
        int lives = player != null ? player.getLives() : 0;
        game.getEventBus().publishGameEnded(outcome == GameState.WIN, lives, game.getRemainingSeconds());
        currentHandler = new GameOverStateHandler(outcome);
        LOG.info("Game ended with {} | Final score: {}", outcome, game.getScoreManager().getScore());
        view.showGameOver(outcome);
    }

    public void onKeyPressed(int keyCode) {
        currentHandler.handleKeyPressed(keyCode, this);
    }

    public void onKeyReleased(int keyCode) {
        currentHandler.handleKeyReleased(keyCode, this);
    }
}
