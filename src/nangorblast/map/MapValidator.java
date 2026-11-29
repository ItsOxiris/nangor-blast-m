package nangorblast.map;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

import nangorblast.block.Block;
import nangorblast.block.BlockFactory;
import nangorblast.block.DestructibleBlock;
import nangorblast.block.IndestructibleBlock;
import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.map.tile.ExitTile;
import nangorblast.map.tile.GateTile;
import nangorblast.map.tile.SwitchTile;

/** Validasi MapData sesuai F00.3 dan F07.1. Kalau gagal, game tidak boleh dimulai. */
public class MapValidator {
    public static final int ENEMY_SPAWN_COUNT = 5;
    private static final String VALID_SYMBOLS = ".#DRPEBXSGgL";

    public void validate(MapData data) throws InvalidMapException {
        checkSize(data);
        checkSymbols(data);
        requireCount(data, 'P', 1, "titik spawn Player (P)");
        requireCount(data, 'E', ENEMY_SPAWN_COUNT, "titik spawn Normal Enemy (E)");
        requireCount(data, 'B', 1, "titik spawn Boss (B)");
        requireCount(data, ExitTile.SYMBOL, 1, "pintu keluar (X)");
        checkBlocks(data);

        int gates = data.count(GateTile.SYMBOL_CLOSED) + data.count(GateTile.SYMBOL_OPEN);
        if (gates > 0 && data.count(SwitchTile.SYMBOL) == 0) {
            throw new InvalidMapException("Map memiliki Gate tetapi tidak memiliki Switch");
        }

        if (!isReachable(data, data.bossSpawn())) {
            throw new InvalidMapException("Player tidak memiliki jalur menuju area Boss " + data.bossSpawn());
        }
        if (!isReachable(data, data.exitPosition())) {
            throw new InvalidMapException("Player tidak memiliki jalur menuju pintu keluar " + data.exitPosition());
        }
    }

    private void checkSize(MapData data) throws InvalidMapException {
        if (data.getRows() != GameMap.HEIGHT) {
            throw new InvalidMapException("Map harus " + GameMap.HEIGHT + " baris, ditemukan " + data.getRows());
        }
        for (int r = 0; r < data.getRows(); r++) {
            String row = data.layout().get(r);
            if (row.length() != GameMap.WIDTH) {
                throw new InvalidMapException("Baris " + (r + 1) + " harus " + GameMap.WIDTH
                        + " karakter, ditemukan " + row.length() + ": \"" + row + "\"");
            }
        }
    }

    private void checkSymbols(MapData data) throws InvalidMapException {
        for (int r = 0; r < data.getRows(); r++) {
            String row = data.layout().get(r);
            for (int c = 0; c < row.length(); c++) {
                char symbol = row.charAt(c);
                if (VALID_SYMBOLS.indexOf(symbol) < 0) {
                    throw new InvalidMapException("Simbol '" + symbol + "' di baris " + (r + 1) + " kolom " + (c + 1)
                            + " tidak dikenal atau tidak didukung " + data.type().getDisplayName());
                }
            }
        }
    }

    private void requireCount(MapData data, char symbol, int expected, String name) throws InvalidMapException {
        int found = data.count(symbol);
        if (found != expected) {
            throw new InvalidMapException("Map harus memiliki tepat " + expected + " " + name + ", ditemukan " + found);
        }
    }

    private void checkBlocks(MapData data) throws InvalidMapException {
        boolean hasIndestructible = false;
        boolean hasDestructible = false;
        for (int r = 0; r < data.getRows(); r++) {
            for (int c = 0; c < GameMap.WIDTH; c++) {
                Position pos = new Position(r, c);
                Block block = BlockFactory.fromSymbol(data.getSymbol(pos), pos).orElse(null);
                hasIndestructible |= block instanceof IndestructibleBlock;
                hasDestructible |= block instanceof DestructibleBlock;
            }
        }
        if (!hasIndestructible) {
            throw new InvalidMapException("Map harus memiliki Indestructible Block");
        }
        if (!hasDestructible) {
            throw new InvalidMapException("Map harus memiliki Destructible Block");
        }
    }

    /**
     * Apakah target bisa dicapai dari spawn Player. Destructible dan Reinforced Block dianggap
     * bisa dilewati (bisa dihancurkan, Pumped Bomb ada sejak awal), Indestructible tidak.
     * Gate awalnya CLOSED, jadi baru boleh dilewati kalau Switch bisa dicapai lebih dulu.
     */
    private boolean isReachable(MapData data, Position target) {
        Set<Position> withoutGates = reachableFrom(data, false);
        if (withoutGates.contains(target)) {
            return true;
        }
        boolean switchReachable = withoutGates.stream().anyMatch(p -> data.getSymbol(p) == SwitchTile.SYMBOL);
        return switchReachable && reachableFrom(data, true).contains(target);
    }

    private Set<Position> reachableFrom(MapData data, boolean gatesOpen) {
        Position start = data.playerSpawn();
        Set<Position> visited = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            for (Direction dir : Direction.values()) {
                Position next = current.move(dir);
                if (!visited.contains(next) && isPassable(data, next, gatesOpen)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    private boolean isPassable(MapData data, Position pos, boolean gatesOpen) {
        if (!data.isInside(pos)) {
            return false;
        }
        char symbol = data.getSymbol(pos);
        if (BlockFactory.fromSymbol(symbol, pos).orElse(null) instanceof IndestructibleBlock) {
            return false;
        }
        if (symbol == GateTile.SYMBOL_CLOSED || symbol == GateTile.SYMBOL_OPEN) {
            return gatesOpen;
        }
        // Laser Trap tetap bisa dilewati, cuma mengurangi nyawa.
        return true;
    }
}
