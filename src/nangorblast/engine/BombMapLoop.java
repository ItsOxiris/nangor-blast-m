package nangorblast.engine;

import nangorblast.bomb.Bomb;
import nangorblast.bomb.Explosion;
import nangorblast.bomb.TimedBomb;
import nangorblast.common.Position;
import nangorblast.enemy.Enemy;
import nangorblast.map.GameMap;
import nangorblast.player.Player;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

public class BombMapLoop extends GameLoopTask {
    public BombMapLoop(Game game, PauseGate pauseGate) {
        super("nb-bomb-map", game, pauseGate, 40L);
    }

    @Override
    protected void tick(double dt) {
        GameMap map = game.getCurrentMap();
        Player player = game.getPlayer();
        if (map == null || player == null) {
            return;
        }

        Queue<Explosion> newlyTriggered = new ArrayDeque<>();
        for (Bomb bomb : game.getBombs().getAll()) {
            if (bomb instanceof TimedBomb timed) {
                timed.tick(dt);
            }
            if (bomb.shouldExplode()) {
                Explosion exp = bomb.explode();
                if (exp != null) {
                    newlyTriggered.add(exp);
                }
            }
        }

        while (!newlyTriggered.isEmpty()) {
            Explosion exp = newlyTriggered.poll();
            game.getExplosions().add(exp);
            resolveExplosionImpact(exp, map, player, newlyTriggered);
        }

        for (Explosion exp : game.getExplosions().getAll()) {
            exp.update(dt);
        }

        game.getBombs().removeIf(b -> !b.isActive());
        game.getExplosions().removeIf(e -> !e.isActive());

        map.update(dt, game::isTileOccupiedByEntity);
        if (!player.isDead() && map.checkHazard(player.getPosition(), player)) {
            player.takeDamage();
            player.relocateIfSpawnBlocked(map, game::isTileOccupiedByEntity);
        }
    }

    private void resolveExplosionImpact(
            Explosion exp,
            GameMap map,
            Player player,
            Queue<Explosion> newlyTriggered
    ) {
        List<Enemy> activeBefore = game.getEnemies().getAll().stream().filter(Enemy::isActive).toList();
        List<Bomb> bombsSnapshot = game.getBombs().getAll();
        List<Position> area = exp.getBlastArea(map);

        int prevLives = player.getLives();
        exp.applyDamage(map, player, activeBefore, bombsSnapshot);
        if (player.getLives() < prevLives && !player.isDead()) {
            player.relocateIfSpawnBlocked(map, game::isTileOccupiedByEntity);
        }

        for (Enemy e : activeBefore) {
            if (!e.isActive()) {
                game.getEventBus().publishEnemyDefeated(e);
            }
        }

        // F02.3.7 & F03.2.6: chain-trigger any active bomb caught in blast area cleanly once.
        for (Bomb bomb : bombsSnapshot) {
            if (bomb.isActive() && area.contains(bomb.getPosition())) {
                Explosion chained = bomb.explode();
                if (chained != null) {
                    newlyTriggered.add(chained);
                }
            }
        }
    }
}
