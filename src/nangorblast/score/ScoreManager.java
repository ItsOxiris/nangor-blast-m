package nangorblast.score;

import nangorblast.enemy.Enemy;
import java.util.concurrent.atomic.AtomicInteger;

public class ScoreManager implements GameEventListener {
    public static final int LIFE_BONUS = 100;
    public static final int TIME_BONUS = 10;

    private final AtomicInteger combatScore = new AtomicInteger(0);
    private final AtomicInteger lifeBonus = new AtomicInteger(0);
    private final AtomicInteger timeBonus = new AtomicInteger(0);

    @Override
    public void onEnemyDefeated(Enemy enemy) {
        if (enemy != null) {
            combatScore.addAndGet(enemy.getScoreValue());
        }
    }

    @Override
    public void onGameEnded(boolean win, int remainingLives, int remainingSeconds) {
        if (win) {
            lifeBonus.set(Math.max(0, remainingLives) * LIFE_BONUS);
            timeBonus.set(Math.max(0, remainingSeconds) * TIME_BONUS);
        } else {
            lifeBonus.set(0);
            timeBonus.set(0);
        }
    }

    public int getCombatScore() {
        return combatScore.get();
    }

    public int getLifeBonus() {
        return lifeBonus.get();
    }

    public int getTimeBonus() {
        return timeBonus.get();
    }

    public int getScore() {
        return combatScore.get() + lifeBonus.get() + timeBonus.get();
    }

    public void reset() {
        combatScore.set(0);
        lifeBonus.set(0);
        timeBonus.set(0);
    }
}
