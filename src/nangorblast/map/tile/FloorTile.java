package nangorblast.map.tile;

import nangorblast.common.Position;

/** Walkable space ('.'). Titik spawn P/E/B juga berupa FloorTile. */
public class FloorTile extends Tile {
    public static final char SYMBOL = '.';

    public FloorTile(Position position) {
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
