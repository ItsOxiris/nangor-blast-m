package nangorblast.map.tile;

import java.util.Objects;

import nangorblast.common.Position;

/**
 * Lantai dasar sebuah sel map. Block diletakkan di atas tile dan disimpan terpisah
 * di {@code GameMap}, jadi tile yang block-nya hancur otomatis bisa dilalui.
 */
public abstract class Tile {
    private final Position position;

    protected Tile(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    public Position getPosition() {
        return position;
    }

    /** Apakah player/enemy boleh berdiri di tile ini (belum memperhitungkan block/entitas). */
    public abstract boolean isWalkable();

    /** Apakah tile ini menghentikan penyebaran Explosion. Default: tidak (F03.2). */
    public boolean stopsExplosion() {
        return false;
    }

    /** Simbol legenda F07.2 untuk tampilan CLI. */
    public abstract char getSymbol();

    /** Kembalikan tile ke kondisi awal (Restart). Default: tidak punya state. */
    public void reset() {
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + position;
    }
}
