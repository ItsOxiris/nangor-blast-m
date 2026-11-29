package nangorblast.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import nangorblast.common.Position;

/**
 * Data mentah map hasil baca file: layout 10 baris x 14 karakter plus posisi spawn dan exit.
 * Belum tentu valid, jadi cek dulu pakai {@link MapValidator} sebelum dibuat {@link GameMap}.
 *
 * <p>Karena immutable, objek ini bisa disimpan sebagai template map untuk restart (F00.4).
 *
 * @param playerSpawn  posisi 'P' pertama, null kalau tidak ada
 * @param bossSpawn    posisi 'B' pertama, null kalau tidak ada
 * @param exitPosition posisi 'X' pertama, null kalau tidak ada
 */
public record MapData(MapType type, List<String> layout, Position playerSpawn, List<Position> enemySpawns,
        Position bossSpawn, Position exitPosition) {

    public MapData {
        Objects.requireNonNull(type, "type");
        layout = List.copyOf(layout);
        enemySpawns = List.copyOf(enemySpawns);
    }

    /** Bikin MapData dari layout, posisi P/E/B/X dicari otomatis. */
    public static MapData fromLayout(MapType type, List<String> layout) {
        Position player = null;
        Position boss = null;
        Position exit = null;
        List<Position> enemies = new ArrayList<>();
        for (int r = 0; r < layout.size(); r++) {
            String row = layout.get(r);
            for (int c = 0; c < row.length(); c++) {
                Position pos = new Position(r, c);
                switch (row.charAt(c)) {
                    case 'P' -> player = player == null ? pos : player;
                    case 'B' -> boss = boss == null ? pos : boss;
                    case 'X' -> exit = exit == null ? pos : exit;
                    case 'E' -> enemies.add(pos);
                    default -> {
                    }
                }
            }
        }
        return new MapData(type, layout, player, enemies, boss, exit);
    }

    public int getRows() {
        return layout.size();
    }

    public boolean isInside(Position pos) {
        return pos.row() >= 0 && pos.row() < layout.size()
                && pos.col() >= 0 && pos.col() < layout.get(pos.row()).length();
    }

    /** Karakter layout di posisi tersebut. */
    public char getSymbol(Position pos) {
        if (!isInside(pos)) {
            throw new IllegalArgumentException("Posisi di luar layout: " + pos);
        }
        return layout.get(pos.row()).charAt(pos.col());
    }

    /** Jumlah kemunculan simbol di seluruh layout. */
    public int count(char symbol) {
        int total = 0;
        for (String row : layout) {
            for (int c = 0; c < row.length(); c++) {
                if (row.charAt(c) == symbol) {
                    total++;
                }
            }
        }
        return total;
    }
}
