package nangorblast.score;

import nangorblast.enemy.Enemy;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameEventBus {
    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(GameEventListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void publishEnemyDefeated(Enemy enemy) {
        for (GameEventListener listener : listeners) {
            listener.onEnemyDefeated(enemy);
        }
    }

    public void publishGameEnded(boolean win, int remainingLives, int remainingSeconds) {
        for (GameEventListener listener : listeners) {
            listener.onGameEnded(win, remainingLives, remainingSeconds);
        }
    }
}
