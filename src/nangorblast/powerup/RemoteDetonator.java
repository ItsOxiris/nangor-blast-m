package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class RemoteDetonator extends PowerUp {

    public RemoteDetonator(Position position) {
        super(PowerUpType.REMOTE_DETONATOR, position);
    }

    @Override
    public void applyPlayer(Player player) {
        player.takeRemote();
    }
}