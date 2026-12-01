package nangorblast.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import nangorblast.common.Position;

/** Data mentah dari file map, belum tentu valid (spawn bisa null). Cek dulu pake MapValidator */
public record MapData(MapType type, List<String> layout, Position playerSpawn, List<Position> enemySpawns,
        Position bossSpawn, Position exitPosition) {
    public MapData {
        Objects.requireNonNull(type, "type");
        layout = List.copyOf(layout);
        enemySpawns = List.copyOf(enemySpawns);
    }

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

    public char getSymbol(Position pos) {
        if (!isInside(pos)) {
            throw new IllegalArgumentException("Posisi di luar layout: " + pos);
        }
        return layout.get(pos.row()).charAt(pos.col());
    }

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
