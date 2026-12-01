package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public abstract class Bomb {
    private Position position;
    private Player owner;
    private int blastRange;
    private boolean active;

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

    public Explosion explode() {
    if (!active) {
        return null;
    }
    owner.releaseActiveBombs();
    active = false;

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
