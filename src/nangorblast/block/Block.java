package nangorblast.block;

import java.util.Objects;

import nangorblast.common.Position;

public abstract class Block {
    private final Position position;
    private volatile boolean active = true;

    protected Block(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    public Position getPosition() {
        return position;
    }

    public boolean isActive() {
        return active;
    }

    /** Selama masih ada di map, semua block ngehalangin player dan enemy */
    public boolean blocksMovement() {
        return active;
    }

    public boolean stopsExplosion() {
        return active;
    }

    public abstract boolean canBeDestroyedBy(boolean canDestroyReinforced);

    public abstract char getSymbol();

    /**
     * synchronized biar kalau 2 explosion kena block yang sama barengan, block-nya cuma hancur sekali.
     * Balikin true kalau block-nya hancur gara-gara explosion ini
     */
    public final synchronized boolean hitByExplosion(boolean canDestroyReinforced) {
        if (!active || !canBeDestroyedBy(canDestroyReinforced)) {
            return false;
        }
        active = false;
        return true;
    }

    /** Balikin block ke kondisi awal (untuk Restart) */
    public synchronized void restore() {
        active = true;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + position + (active ? "" : "[destroyed]");
    }
}
