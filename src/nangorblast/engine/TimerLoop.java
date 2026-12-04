package nangorblast.engine;

public class TimerLoop extends GameLoopTask {
    private double accumulatedSeconds = 0.0;

    public TimerLoop(Game game, PauseGate pauseGate) {
        super("nb-timer", game, pauseGate, 100L);
    }

    @Override
    protected void tick(double dt) {
        if (game.getGameState() != GameState.PLAYING) {
            return;
        }
        accumulatedSeconds += dt;
        while (accumulatedSeconds >= 1.0) {
            accumulatedSeconds -= 1.0;
            game.decrementTimer();
        }
    }
}
