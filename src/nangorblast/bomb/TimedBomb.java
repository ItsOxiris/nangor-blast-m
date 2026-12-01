package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public abstract class TimedBomb extends Bomb {
    private double fuseTime;

    public TimedBomb(Player owner, Position putPosition, double fuseTime) {
        super(owner, putPosition);
        this.fuseTime = fuseTime;
    }

    @Override
    public boolean shouldExplode() {
        return isActive() && fuseTime <= 0;
    }

    public void tick(double deltaTime) {
        fuseTime -= deltaTime;
        if (fuseTime < 0) {
            fuseTime = 0;
        }
    }
}