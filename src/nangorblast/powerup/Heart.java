package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class Heart extends PowerUp {

    public Heart(Position position) {
        super(PowerUpType.HEART, position);
    }

    @Override
    public void applyPlayer(Player player) {
        player.addLife();
    }
}