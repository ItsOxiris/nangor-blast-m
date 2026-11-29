package nangorblast.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * Wadah 2D generik dengan ukuran tetap, diakses lewat {@link Position}.
 *
 * @param <T> tipe isi setiap sel (mis. Tile)
 */
public class Grid<T> {
    private final int rows;
    private final int cols;
    private final Object[][] cells;

    public Grid(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Ukuran grid harus positif: " + rows + "x" + cols);
        }
        this.rows = rows;
        this.cols = cols;
        this.cells = new Object[rows][cols];
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean isInside(Position pos) {
        return pos != null && pos.row() >= 0 && pos.row() < rows && pos.col() >= 0 && pos.col() < cols;
    }

    @SuppressWarnings("unchecked")
    public T get(Position pos) {
        checkInside(pos);
        return (T) cells[pos.row()][pos.col()];
    }

    public void set(Position pos, T value) {
        checkInside(pos);
        cells[pos.row()][pos.col()] = Objects.requireNonNull(value);
    }

    /** Iterasi baris demi baris, kiri ke kanan. */
    public void forEach(BiConsumer<Position, T> action) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position pos = new Position(r, c);
                action.accept(pos, get(pos));
            }
        }
    }

    /** Ambil semua isi yang merupakan instance dari {@code type}. */
    public <S extends T> List<S> findAll(Class<S> type) {
        List<S> result = new ArrayList<>();
        forEach((pos, value) -> {
            if (type.isInstance(value)) {
                result.add(type.cast(value));
            }
        });
        return result;
    }

    private void checkInside(Position pos) {
        if (!isInside(pos)) {
            throw new IndexOutOfBoundsException("Posisi " + pos + " di luar grid " + rows + "x" + cols);
        }
    }
}
