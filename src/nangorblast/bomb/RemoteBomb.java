package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class RemoteBomb extends Bomb {

    private volatile boolean triggered;

    public RemoteBomb(Player owner, Position putPosition) {
        super(owner, putPosition);
        this.triggered = false;
    }

    @Override
    public boolean shouldExplode() {
        return isActive() && triggered;
    }

    @Override
    public int calculateRange() {
        return getBlastRange();
    }

    public void detonate() {
        triggered = true;
    }
}