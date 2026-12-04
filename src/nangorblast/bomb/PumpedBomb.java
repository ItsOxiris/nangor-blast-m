package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class PumpedBomb extends TimedBomb {

    private static final double FUSE_TIME = 4.5;
    private static final int RANGE_BONUS = 2;
    private static final int MAX_RANGE = 7;

    public PumpedBomb(Player owner, Position putPosition) {
        super(owner, putPosition, FUSE_TIME);
    }

    @Override
    public int calculateRange() {
        return Math.min(getBlastRange() + RANGE_BONUS, MAX_RANGE);
    }

    @Override
    public boolean canDestroyReinforced() {
        return true;
    }

    @Override
    public int getBossDamage() {
        return 2;
    }
}