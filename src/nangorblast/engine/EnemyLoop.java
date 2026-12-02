package nangorblast.engine;

import nangorblast.common.Position;
import nangorblast.enemy.Altair;
import nangorblast.enemy.BossEnemy;
import nangorblast.enemy.Cerberus;
import nangorblast.enemy.Enemy;
import nangorblast.map.GameMap;
import nangorblast.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EnemyLoop extends GameLoopTask {
    private static final Logger LOG = LoggerFactory.getLogger(EnemyLoop.class);

    public EnemyLoop(Game game, PauseGate pauseGate) {
        super("nb-enemy", game, pauseGate, 50L);
    }

    @Override
    protected void tick(double dt) {
        GameMap map = game.getCurrentMap();
        Player player = game.getPlayer();
        if (map == null || player == null || player.isDead()) {
            return;
        }

        boolean cerberusAlive = false;
        for (Enemy enemy : game.getEnemies().getAll()) {
            if (!enemy.isActive()) {
                continue;
            }
            if (enemy instanceof Cerberus) {
                cerberusAlive = true;
            }
            Position selfPos = enemy.getPosition();
            enemy.update(
                    dt,
                    map,
                    player.getPosition(),
                    pos -> game.hasActiveBombAt(pos) || hasOtherEnemyAt(pos, selfPos)
            );

            if (enemy instanceof BossEnemy boss) {
                if (boss.hitsPlayer(player.getPosition())) {
                    player.takeDamage();
                    player.relocateIfSpawnBlocked(map, game::isTileOccupiedByEntity);
                }
            } else if (enemy.getPosition().equals(player.getPosition())) {
                player.takeDamage();
                player.relocateIfSpawnBlocked(map, game::isTileOccupiedByEntity);
            }
        }

        // F05.3.6: Altair spawns in the boss arena immediately once Cerberus is defeated.
        if (!cerberusAlive && !game.isAltairSpawned() && game.getMapTemplate() != null) {
            game.setAltairSpawned(true);
            Position bossSpawn = game.getMapTemplate().bossSpawn();
            game.getEnemies().add(new Altair(bossSpawn));
            LOG.info("Cerberus defeated; spawned Altair at {}", bossSpawn);
        }

        game.getEnemies().removeIf(e -> !e.isActive());
    }

    private boolean hasOtherEnemyAt(Position target, Position selfPos) {
        return game.getEnemies().getAll().stream()
                .anyMatch(e -> e.isActive() && !e.getPosition().equals(selfPos) && e.getPosition().equals(target));
    }
}
