package nangorblast.map.tile;

import nangorblast.common.Position;

/** Switch ('S'). Efeknya dijalankan oleh EnvironmentMechanism ketika player memasuki tile ini. */
public class SwitchTile extends Tile {
    public static final char SYMBOL = 'S';

    public SwitchTile(Position position) {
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
