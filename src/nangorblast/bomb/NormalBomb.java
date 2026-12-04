package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class NormalBomb extends TimedBomb {

    private static final double FUSE_TIME = 3.0;

    public NormalBomb(Player owner, Position putPosition) {
        super(owner, putPosition, FUSE_TIME);
    }

    @Override
    public int calculateRange() {
        return getOwner().getBlastRange();
    }
}