package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public abstract class Bomb {
    private final Position position;
    private final Player owner;
    private final int blastRange;
    private volatile boolean active;

    public Bomb(Player owner, Position putPosition) {
        this.owner = owner;
        this.position = putPosition;
        this.blastRange = owner.getBlastRange();
        this.active = true;
    }

    public abstract boolean shouldExplode();

    public abstract int calculateRange();

    public boolean canDestroyReinforced() {
        return false;
    }

    public int getBossDamage() {
        return 1;
    }

    public synchronized Explosion explode() {
        if (!active) {
            return null;
        }
        active = false;
        owner.releaseActiveBombs();
        return new Explosion(getPosition(), calculateRange(), getOwner(), canDestroyReinforced(), getBossDamage());
    }

    public Position getPosition() {
        return position;
    }

    public Player getOwner() {
        return owner;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public boolean isActive() {
        return active;
    }


}
