package nangorblast.engine;

import nangorblast.common.Direction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class GameEngine {
    private static final Logger LOG = LoggerFactory.getLogger(GameEngine.class);

    private final BlockingQueue<Command> commandQueue = new LinkedBlockingQueue<>(64);
    private final List<Direction> heldDirections = new CopyOnWriteArrayList<>();
    private final PauseGate pauseGate = new PauseGate();
    private final GameOverChecker checker = new GameOverChecker();
    private final List<GameLoopTask> tasks = new ArrayList<>();
    private ExecutorService executor;

    public synchronized void start(Game game, Runnable onRepaint, Consumer<GameState> onGameOver) {
        stop();
        commandQueue.clear();
        heldDirections.clear();
        pauseGate.resume();

        tasks.add(new PlayerActionLoop(game, pauseGate, commandQueue, heldDirections));
        tasks.add(new BombMapLoop(game, pauseGate));
        tasks.add(new EnemyLoop(game, pauseGate));
        tasks.add(new TimerLoop(game, pauseGate));
        tasks.add(new UiSyncLoop(game, pauseGate, checker, onRepaint, onGameOver));

        executor = Executors.newFixedThreadPool(tasks.size());
        for (GameLoopTask task : tasks) {
            executor.submit(task);
        }
        LOG.info("Started {} game loop threads", tasks.size());
    }

    public void submitCommand(Command command) {
        if (command != null && !pauseGate.isPaused()) {
            commandQueue.offer(command);
        }
    }

    public void setDirectionHeld(Direction dir, boolean held) {
        if (held) {
            if (!heldDirections.contains(dir)) {
                heldDirections.add(dir);
            }
        } else {
            heldDirections.remove(dir);
        }
    }

    public synchronized void pause() {
        heldDirections.clear();
        commandQueue.clear();
        pauseGate.pause();
    }

    public synchronized void resume() {
        pauseGate.resume();
    }

    public boolean isPaused() {
        return pauseGate.isPaused();
    }

    public synchronized void stop() {
        heldDirections.clear();
        commandQueue.clear();
        for (GameLoopTask task : tasks) {
            task.stop();
        }
        pauseGate.resume();
        if (executor != null) {
            executor.shutdownNow();
            try {
                executor.awaitTermination(300, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            executor = null;
        }
        tasks.clear();
    }
}
