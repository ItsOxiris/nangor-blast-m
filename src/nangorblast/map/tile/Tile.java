package nangorblast.map.tile;

import java.util.Objects;

import nangorblast.common.Position;

/** Block disimpen terpisah di GameMap, jadi tile bekas block hancur otomatis bisa dilewatin */
public abstract class Tile {
    private final Position position;

    protected Tile(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    public Position getPosition() {
        return position;
    }

    /** Belum ngecek block/entitas di atasnya */
    public abstract boolean isWalkable();

    public boolean stopsExplosion() {
        return false;
    }

    public abstract char getSymbol();

    public void reset() {
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + position;
    }
}
