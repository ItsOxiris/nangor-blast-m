package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class SpeedUp extends PowerUp {

    public SpeedUp(Position position) {
        super(PowerUpType.SPEED_UP, position);
    }

    @Override
    public void applyPlayer(Player player) {
        player.addSpeed();
    }
}