package nangorblast.map.tile;

import nangorblast.common.Position;

/**
 * Pintu keluar ('X'). Selalu bisa diinjak. Syarat WIN (semua enemy dan boss kalah)
 * dicek oleh Game Flow (F09.4), bukan oleh tile ini.
 */
public class ExitTile extends Tile {
    public static final char SYMBOL = 'X';

    public ExitTile(Position position) {
        super(position);
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public char getSymbol() {
        return SYMBOL;
    }
}
