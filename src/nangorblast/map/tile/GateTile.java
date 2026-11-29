package nangorblast.map.tile;

import java.util.function.Predicate;

import nangorblast.common.Position;

/**
 * Gate ('G' tertutup, 'g' terbuka). Aturan Umum Gate F07.3:
 * <ul>
 *   <li>Mulai dalam kondisi CLOSED.</li>
 *   <li>OPEN: bisa dilewati player/enemy dan Explosion.</li>
 *   <li>CLOSED: menghalangi player/enemy dan menghentikan Explosion.</li>
 *   <li>Penutupan ditunda sampai tile kosong dari player, enemy, maupun bomb.</li>
 * </ul>
 * State dibaca thread input/enemy dan diubah thread Bomb &amp; Map, jadi dipakai synchronized.
 */
public class GateTile extends Tile {
    public static final char SYMBOL_CLOSED = 'G';
    public static final char SYMBOL_OPEN = 'g';

    private GateState state = GateState.CLOSED;
    private boolean closeRequested = false;

    public GateTile(Position position) {
        super(position);
    }

    public synchronized GateState getState() {
        return state;
    }

    /** True jika gate sudah diminta menutup tetapi masih tertahan entitas di atasnya. */
    public synchronized boolean isClosePending() {
        return closeRequested;
    }

    /** Buka gate sekarang juga dan batalkan permintaan tutup yang tertunda. */
    public synchronized void open() {
        state = GateState.OPEN;
        closeRequested = false;
    }

    /** Minta gate menutup. Penutupan sebenarnya terjadi di {@link #tryClose(Predicate)}. */
    public synchronized void requestClose() {
        if (state == GateState.OPEN) {
            closeRequested = true;
        }
    }

    /**
     * Tutup gate jika ada permintaan tutup dan tile-nya sudah kosong.
     *
     * @param occupied true jika posisi sedang ditempati player, enemy, atau bomb
     * @return true jika gate benar-benar menutup pada pemanggilan ini
     */
    public synchronized boolean tryClose(Predicate<Position> occupied) {
        if (!closeRequested || occupied.test(getPosition())) {
            return false;
        }
        state = GateState.CLOSED;
        closeRequested = false;
        return true;
    }

    @Override
    public synchronized boolean isWalkable() {
        return state == GateState.OPEN;
    }

    @Override
    public synchronized boolean stopsExplosion() {
        return state == GateState.CLOSED;
    }

    @Override
    public synchronized char getSymbol() {
        return state == GateState.OPEN ? SYMBOL_OPEN : SYMBOL_CLOSED;
    }

    @Override
    public synchronized void reset() {
        state = GateState.CLOSED;
        closeRequested = false;
    }
}
