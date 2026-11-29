package nangorblast.map;

import nangorblast.common.Grid;
import nangorblast.map.mechanism.BlackFortressMechanism;
import nangorblast.map.mechanism.EnvironmentMechanism;
import nangorblast.map.tile.GateTile;
import nangorblast.map.tile.LaserTrapTile;
import nangorblast.map.tile.SwitchTile;
import nangorblast.map.tile.Tile;

/** Tipe map F07.3. Kelompok M mengimplementasikan BLACK_FORTRESS (tipe E). */
public enum MapType {
    BLACK_FORTRESS("Black Fortress") {
        @Override
        EnvironmentMechanism createMechanism(Grid<Tile> tiles) {
            return new BlackFortressMechanism(
                    tiles.findAll(GateTile.class),
                    tiles.findAll(LaserTrapTile.class),
                    tiles.findAll(SwitchTile.class));
        }
    };

    private final String displayName;

    MapType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Factory method: setiap tipe map membuat mekanisme lingkungannya sendiri. */
    abstract EnvironmentMechanism createMechanism(Grid<Tile> tiles);
}
