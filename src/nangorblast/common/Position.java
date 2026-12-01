package nangorblast.common;

public record Position(int row, int col) {

    public Position move(Direction direction) {
        return move(direction, 1);
    }

    public Position move(Direction direction, int steps) {
        return new Position(row + direction.getDeltaRow() * steps, col + direction.getDeltaCol() * steps);
    }

    /** Jarak Manhattan */
    public int distanceTo(Position other) {
        return Math.abs(row - other.row) + Math.abs(col - other.col);
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
