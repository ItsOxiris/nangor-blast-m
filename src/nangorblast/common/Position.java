package nangorblast.common;

/**
 * Koordinat pada grid map. Baris dan kolom dimulai dari 0 (pojok kiri atas).
 * Immutable sehingga aman dibagikan antar-thread dan dipakai sebagai key HashMap.
 */
public record Position(int row, int col) {

    /** Posisi tetangga satu langkah ke arah {@code direction}. */
    public Position move(Direction direction) {
        return move(direction, 1);
    }

    /** Posisi {@code steps} langkah ke arah {@code direction}. */
    public Position move(Direction direction, int steps) {
        return new Position(row + direction.getDeltaRow() * steps, col + direction.getDeltaCol() * steps);
    }

    /** Jarak Manhattan, berguna untuk jarak deteksi enemy atau pencarian tile terdekat. */
    public int distanceTo(Position other) {
        return Math.abs(row - other.row) + Math.abs(col - other.col);
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
