package nangorblast.engine;

import nangorblast.bomb.Bomb;
import nangorblast.bomb.Explosion;
import nangorblast.common.EntityRegistry;
import nangorblast.common.Position;
import nangorblast.enemy.BossEnemy;
import nangorblast.enemy.Enemy;
import nangorblast.map.GameMap;
import nangorblast.map.MapData;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
import nangorblast.score.GameEventBus;
import nangorblast.score.ScoreManager;
import java.util.concurrent.atomic.AtomicInteger;

public class Game {
    public static final int INITIAL_TIMER_SECONDS = 300;

    private volatile MapData mapTemplate;
    private volatile GameMap currentMap;
    private volatile Player player;
    private final EntityRegistry<Enemy> enemies = new EntityRegistry<>();
    private final EntityRegistry<Bomb> bombs = new EntityRegistry<>();
    private final EntityRegistry<Explosion> explosions = new EntityRegistry<>();
    private final EntityRegistry<PowerUp> powerUps = new EntityRegistry<>();
    private final ScoreManager scoreManager = new ScoreManager();
    private final GameEventBus eventBus = new GameEventBus();
    private final AtomicInteger remainingSeconds = new AtomicInteger(INITIAL_TIMER_SECONDS);
    private volatile GameState gameState = GameState.MENU;
    private volatile boolean altairSpawned = false;

    public Game() {
        eventBus.subscribe(scoreManager);
    }

    public MapData getMapTemplate() {
        return mapTemplate;
    }

    public void setMapTemplate(MapData mapTemplate) {
        this.mapTemplate = mapTemplate;
    }

    public GameMap getCurrentMap() {
        return currentMap;
    }

    public void setCurrentMap(GameMap currentMap) {
        this.currentMap = currentMap;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public EntityRegistry<Enemy> getEnemies() {
        return enemies;
    }

    public EntityRegistry<Bomb> getBombs() {
        return bombs;
    }

    public EntityRegistry<Explosion> getExplosions() {
        return explosions;
    }

    public EntityRegistry<PowerUp> getPowerUps() {
        return powerUps;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public GameEventBus getEventBus() {
        return eventBus;
    }

    public int getRemainingSeconds() {
        return remainingSeconds.get();
    }

    public void resetTimer() {
        remainingSeconds.set(INITIAL_TIMER_SECONDS);
    }

    public int decrementTimer() {
        return remainingSeconds.updateAndGet(v -> Math.max(0, v - 1));
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public boolean isAltairSpawned() {
        return altairSpawned;
    }

    public void setAltairSpawned(boolean altairSpawned) {
        this.altairSpawned = altairSpawned;
    }

    public boolean hasActiveBombAt(Position pos) {
        return bombs.getAll().stream().anyMatch(b -> b.isActive() && b.getPosition().equals(pos));
    }

    public boolean hasActiveEnemyAt(Position pos) {
        return enemies.getAll().stream().anyMatch(e -> e.isActive() && e.getPosition().equals(pos));
    }

    public boolean isTileOccupiedByEntity(Position pos) {
        Player p = player;
        if (p != null && !p.isDead() && p.getPosition().equals(pos)) {
            return true;
        }
        return hasActiveBombAt(pos) || hasActiveEnemyAt(pos);
    }

    public BossEnemy getActiveBoss() {
        for (Enemy e : enemies.getAll()) {
            if (e instanceof BossEnemy boss && boss.isActive()) {
                return boss;
            }
        }
        return null;
    }

    public boolean areAllEnemiesDefeated() {
        return altairSpawned && enemies.getAll().stream().noneMatch(Enemy::isActive);
    }

    public void clearAll() {
        enemies.clear();
        bombs.clear();
        explosions.clear();
        powerUps.clear();
        altairSpawned = false;
    }
}
