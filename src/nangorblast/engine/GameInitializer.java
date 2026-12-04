package nangorblast.engine;

import nangorblast.block.Block;
import nangorblast.block.DestructibleBlock;
import nangorblast.common.Position;
import nangorblast.enemy.Cerberus;
import nangorblast.enemy.NormalEnemy;
import nangorblast.map.GameMap;
import nangorblast.map.InvalidMapException;
import nangorblast.map.MapData;
import nangorblast.map.MapLoader;
import nangorblast.map.MapValidator;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUpFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class GameInitializer {
    private static final Logger LOG = LoggerFactory.getLogger(GameInitializer.class);
    private static final double DROP_CHANCE = 0.30;

    private final MapLoader loader = new MapLoader();
    private final MapValidator validator = new MapValidator();

    public void initialize(Game game, String mapPath) throws InvalidMapException {
        MapData data = loader.load(mapPath);
        validator.validate(data);
        game.setMapTemplate(data);
        spawnWorld(game, data);
        LOG.info("Initialized {} from {}", data.type().getDisplayName(), mapPath);
    }

    public void restart(Game game) {
        MapData data = game.getMapTemplate();
        if (data == null) {
            throw new IllegalStateException("Cannot restart before map is initialized");
        }
        spawnWorld(game, data);
        LOG.info("Restarted game to initial state");
    }

    private void spawnWorld(Game game, MapData data) {
        game.clearAll();
        game.getScoreManager().reset();
        game.resetTimer();

        GameMap map = new GameMap(data);
        // F06.3.9: guarantee at least one Remote Detonator in the first standard DestructibleBlock.
        Position guaranteedRemotePos = map.getAllBlocks().stream()
                .filter(b -> b.getClass() == DestructibleBlock.class)
                .map(Block::getPosition)
                .min(Comparator.comparingInt(Position::row).thenComparingInt(Position::col))
                .orElse(null);

        map.addBlockDestroyedListener(block -> {
            if (block instanceof DestructibleBlock db && db.canDropPowerUp()
                    && block.getClass() == DestructibleBlock.class) {
                Position pos = block.getPosition();
                if (pos.equals(guaranteedRemotePos)) {
                    game.getPowerUps().add(PowerUpFactory.createRemote(pos));
                } else if (ThreadLocalRandom.current().nextDouble() < DROP_CHANCE) {
                    game.getPowerUps().add(PowerUpFactory.createRandom(pos));
                }
            }
        });

        game.setCurrentMap(map);
        game.setPlayer(new Player(data.playerSpawn()));

        List<Position> enemySpawns = data.enemySpawns();
        for (int i = 0; i < enemySpawns.size(); i++) {
            boolean chaser = (i % 2 == 1);
            game.getEnemies().add(new NormalEnemy(enemySpawns.get(i), chaser));
        }
        game.getEnemies().add(new Cerberus(data.bossSpawn()));
        game.setGameState(GameState.PLAYING);
    }
}
