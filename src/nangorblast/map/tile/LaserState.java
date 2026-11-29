package nangorblast.map.tile;

public enum LaserState {
    /** Laser menyala dan memberi damage. */
    ACTIVE,
    /** Laser mati karena Switch. */
    INACTIVE,
    /** Laser masih mati, tapi akan menyala 1 detik lagi. */
    WARNING
}
