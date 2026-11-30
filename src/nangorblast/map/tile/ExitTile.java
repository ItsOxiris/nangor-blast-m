package nangorblast.map.tile;

import nangorblast.common.Position;

/** Syarat WIN dicek di Game Flow, bukan di sini */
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
