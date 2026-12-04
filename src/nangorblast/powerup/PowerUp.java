package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.player.Player;

public abstract class PowerUp {
    private final PowerUpType type;
    private volatile boolean active;
    private final Position position;

    public PowerUp(PowerUpType type, Position position) {
        this.type = type;
        this.position = position;
        this.active = true;
    }

    public abstract void applyPlayer(Player player);

    public PowerUpType getType() {
        return type;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isActive() {
        return active;
    }

    public void take() {
        active = false;
    }

}