package nangorblast.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class GameLoopTask implements Runnable {
    private static final Logger LOG = LoggerFactory.getLogger(GameLoopTask.class);
    private static final double MAX_DT_SECONDS = 0.10;

    protected final Game game;
    protected final PauseGate pauseGate;
    private final String threadName;
    private final long tickMillis;
    private volatile boolean running = true;

    protected GameLoopTask(String threadName, Game game, PauseGate pauseGate, long tickMillis) {
        this.threadName = threadName;
        this.game = game;
        this.pauseGate = pauseGate;
        this.tickMillis = tickMillis;
    }

    public void stop() {
        running = false;
    }

    @Override
    public final void run() {
        Thread.currentThread().setName(threadName);
        long lastNanos = System.nanoTime();
        try {
            while (running && !Thread.currentThread().isInterrupted()) {
                if (pauseGate.isPaused()) {
                    pauseGate.awaitIfPaused();
                    // Reset timestamp after unpausing so paused wall-clock time is never added to dt.
                    lastNanos = System.nanoTime();
                }
                long now = System.nanoTime();
                double dt = Math.min(MAX_DT_SECONDS, (now - lastNanos) / 1_000_000_000.0);
                lastNanos = now;

                tick(dt);

                long elapsedMillis = (System.nanoTime() - now) / 1_000_000L;
                long sleepMillis = tickMillis - elapsedMillis;
                if (sleepMillis > 0) {
                    Thread.sleep(sleepMillis);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            LOG.error("Unhandled error in loop {}", threadName, e);
        }
    }

    protected abstract void tick(double dt);
}
