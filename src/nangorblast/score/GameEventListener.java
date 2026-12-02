package nangorblast.score;

import nangorblast.enemy.Enemy;

public interface GameEventListener {
    void onEnemyDefeated(Enemy enemy);

    void onGameEnded(boolean win, int remainingLives, int remainingSeconds);
}
