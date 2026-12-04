package nangorblast.engine;

import java.util.Optional;
import java.util.function.Consumer;

public class UiSyncLoop extends GameLoopTask {
    private final GameOverChecker checker;
    private final Runnable onRepaint;
    private final Consumer<GameState> onGameOver;
    private boolean gameOverTriggered = false;

    public UiSyncLoop(
            Game game,
            PauseGate pauseGate,
            GameOverChecker checker,
            Runnable onRepaint,
            Consumer<GameState> onGameOver
    ) {
        super("nb-ui-sync", game, pauseGate, 33L);
        this.checker = checker;
        this.onRepaint = onRepaint;
        this.onGameOver = onGameOver;
    }

    @Override
    protected void tick(double dt) {
        onRepaint.run();
        if (!gameOverTriggered && game.getGameState() == GameState.PLAYING) {
            Optional<GameState> outcome = checker.check(game);
            if (outcome.isPresent()) {
                gameOverTriggered = true;
                onGameOver.accept(outcome.get());
            }
        }
    }
}
