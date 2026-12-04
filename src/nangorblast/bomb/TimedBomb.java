package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public abstract class TimedBomb extends Bomb {
    private volatile double fuseTime;

    public TimedBomb(Player owner, Position putPosition, double fuseTime) {
        super(owner, putPosition);
        this.fuseTime = fuseTime;
    }

    public double getFuseTime() {
        return fuseTime;
    }

    @Override
    public boolean shouldExplode() {
        return isActive() && fuseTime <= 0;
    }

    public synchronized void tick(double deltaTime) {
        fuseTime = Math.max(0, fuseTime - deltaTime);
    }
}