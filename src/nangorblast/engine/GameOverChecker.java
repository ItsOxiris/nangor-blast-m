package nangorblast.engine;

import nangorblast.map.GameMap;
import nangorblast.map.tile.ExitTile;
import nangorblast.player.Player;
import java.util.Optional;

public class GameOverChecker {
    public Optional<GameState> check(Game game) {
        Player player = game.getPlayer();
        GameMap map = game.getCurrentMap();
        if (player == null || map == null) {
            return Optional.empty();
        }
        if (player.isDead() || game.getRemainingSeconds() <= 0) {
            return Optional.of(GameState.LOSE);
        }
        if (game.areAllEnemiesDefeated() && map.getTile(player.getPosition()) instanceof ExitTile) {
            return Optional.of(GameState.WIN);
        }
        return Optional.empty();
    }
}
