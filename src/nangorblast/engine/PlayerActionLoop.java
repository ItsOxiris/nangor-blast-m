package nangorblast.engine;

import nangorblast.bomb.Bomb;
import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.GameMap;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
import java.util.List;
import java.util.concurrent.BlockingQueue;

public class PlayerActionLoop extends GameLoopTask {
    private static final double BASE_MOVE_COOLDOWN = 0.16;

    private final BlockingQueue<Command> commandQueue;
    private final List<Direction> heldDirections;
    private double moveCooldown = 0.0;

    public PlayerActionLoop(
            Game game,
            PauseGate pauseGate,
            BlockingQueue<Command> commandQueue,
            List<Direction> heldDirections
    ) {
        super("nb-player", game, pauseGate, 20L);
        this.commandQueue = commandQueue;
        this.heldDirections = heldDirections;
    }

    @Override
    protected void tick(double dt) {
        Player player = game.getPlayer();
        GameMap map = game.getCurrentMap();
        if (player == null || map == null || player.isDead()) {
            commandQueue.clear();
            return;
        }

        player.update(dt);
        if (moveCooldown > 0) {
            moveCooldown = Math.max(0, moveCooldown - dt);
        }

        Command cmd;
        while ((cmd = commandQueue.poll()) != null) {
            switch (cmd) {
                case MOVE_UP -> tryStep(player, map, Direction.UP);
                case MOVE_DOWN -> tryStep(player, map, Direction.DOWN);
                case MOVE_LEFT -> tryStep(player, map, Direction.LEFT);
                case MOVE_RIGHT -> tryStep(player, map, Direction.RIGHT);
                case PLACE_BOMB -> {
                    if (!game.hasActiveBombAt(player.getPosition())) {
                        Bomb placed = player.placeBomb(map);
                        if (placed != null) {
                            game.getBombs().add(placed);
                        }
                    }
                }
                case SWITCH_BOMB -> player.switchBomb();
                case DETONATE -> player.detonateAll(game.getBombs().getAll());
                case PAUSE -> {
                }
            }
        }

        if (!heldDirections.isEmpty()) {
            tryStep(player, map, heldDirections.getLast());
        }

        collectPowerUps(player);
    }

    private void tryStep(Player player, GameMap map, Direction dir) {
        player.setDirection(dir);
        if (moveCooldown > 0) {
            return;
        }
        Position target = player.getPosition().move(dir);
        if (game.hasActiveEnemyAt(target)) {
            player.takeDamage();
            player.relocateIfSpawnBlocked(map, game::isTileOccupiedByEntity);
            return;
        }
        if (game.hasActiveBombAt(target)) {
            return;
        }
        if (player.move(dir, map)) {
            moveCooldown = BASE_MOVE_COOLDOWN / player.getSpeed();
            map.onPlayerEnter(player.getPosition());
            collectPowerUps(player);
        }
    }

    private void collectPowerUps(Player player) {
        Position pos = player.getPosition();
        for (PowerUp p : game.getPowerUps().getAll()) {
            if (p.isActive() && p.getPosition().equals(pos)) {
                player.gainPowerUp(p);
            }
        }
        game.getPowerUps().removeIf(p -> !p.isActive());
    }
}
