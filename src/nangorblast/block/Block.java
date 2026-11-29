package nangorblast.block;

import java.util.Objects;

import nangorblast.common.Position;

/**
 * F04 - Block. Objek map yang menghalangi pergerakan dan penyebaran Explosion.
 *
 * <p>Block tidak pernah dihapus dari koleksi map. Block yang hancur cukup ditandai
 * {@code active = false} sehingga Restart (F00.4) tinggal memanggil {@link #restore()}.
 */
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

    /** Selama masih ada di map, semua jenis block menghalangi player dan enemy. */
    public boolean blocksMovement() {
        return active;
    }

    /** Selama masih ada di map, semua jenis block menghentikan penyebaran Explosion. */
    public boolean stopsExplosion() {
        return active;
    }

    /**
     * Apakah block ini bisa dihancurkan oleh sebuah Explosion.
     *
     * @param canDestroyReinforced true jika Explosion berasal dari Pumped Bomb
     */
    public abstract boolean canBeDestroyedBy(boolean canDestroyReinforced);

    /** Simbol legenda F07.2 untuk tampilan CLI. */
    public abstract char getSymbol();

    /**
     * Dipanggil ketika block berada di jalur Explosion.
     * Synchronized supaya dua Explosion yang mengenai block yang sama secara bersamaan
     * hanya menghancurkannya sekali (dan hanya sekali memicu drop Power-Up).
     *
     * @return true jika block hancur karena Explosion ini
     */
    public final synchronized boolean hitByExplosion(boolean canDestroyReinforced) {
        if (!active || !canBeDestroyedBy(canDestroyReinforced)) {
            return false;
        }
        active = false;
        return true;
    }

    /** Kembalikan block ke kondisi awal (untuk Restart). */
    public synchronized void restore() {
        active = true;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + position + (active ? "" : "[destroyed]");
    }
}
