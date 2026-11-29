package nangorblast.map.tile;

import java.util.HashSet;
import java.util.Set;

import nangorblast.common.Position;

/**
 * Laser Trap ('L'). Selalu bisa diinjak, tetapi memberi damage ke player selama ACTIVE.
 * Tidak menghalangi Explosion.
 *
 * <p>"Player hanya menerima satu damage dari setiap Laser Trap dalam satu periode aktif":
 * setiap target yang sudah kena dicatat dan catatan dikosongkan setiap kali laser menyala lagi.
 */
public class LaserTrapTile extends Tile {
    public static final char SYMBOL_ACTIVE = 'L';
    public static final char SYMBOL_WARNING = '!';
    public static final char SYMBOL_INACTIVE = 'l';

    private LaserState state = LaserState.ACTIVE;
    private final Set<Object> hitThisPeriod = new HashSet<>();

    public LaserTrapTile(Position position) {
        super(position);
    }

    public synchronized LaserState getState() {
        return state;
    }

    public synchronized boolean isActive() {
        return state == LaserState.ACTIVE;
    }

    /** Nyalakan laser dan mulai periode aktif baru. */
    public synchronized void activate() {
        if (state != LaserState.ACTIVE) {
            state = LaserState.ACTIVE;
            hitThisPeriod.clear();
        }
    }

    public synchronized void deactivate() {
        state = LaserState.INACTIVE;
    }

    /** Tampilkan peringatan sebelum laser menyala kembali. */
    public synchronized void warn() {
        if (state == LaserState.INACTIVE) {
            state = LaserState.WARNING;
        }
    }

    /**
     * Cek apakah {@code target} (mis. objek Player) yang berdiri di tile ini harus menerima damage.
     * Mengembalikan true paling banyak sekali per target per periode aktif.
     */
    public synchronized boolean tryHit(Object target) {
        return state == LaserState.ACTIVE && hitThisPeriod.add(target);
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public synchronized char getSymbol() {
        return switch (state) {
            case ACTIVE -> SYMBOL_ACTIVE;
            case WARNING -> SYMBOL_WARNING;
            case INACTIVE -> SYMBOL_INACTIVE;
        };
    }

    @Override
    public synchronized void reset() {
        state = LaserState.ACTIVE;
        hitThisPeriod.clear();
    }
}
