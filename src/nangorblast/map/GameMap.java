package nangorblast.map;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import nangorblast.block.Block;
import nangorblast.block.BlockDestroyedListener;
import nangorblast.block.BlockFactory;
import nangorblast.common.Direction;
import nangorblast.common.Grid;
import nangorblast.common.Position;
import nangorblast.map.mechanism.EnvironmentMechanism;
import nangorblast.map.tile.ExitTile;
import nangorblast.map.tile.FloorTile;
import nangorblast.map.tile.GateTile;
import nangorblast.map.tile.LaserTrapTile;
import nangorblast.map.tile.SwitchTile;
import nangorblast.map.tile.Tile;

public class GameMap {
    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;

    private final MapData data;
    private final Grid<Tile> tiles;
    private final Map<Position, Block> blocks;
    private final EnvironmentMechanism mechanism;
    private final List<BlockDestroyedListener> destroyListeners = new CopyOnWriteArrayList<>();

    public GameMap(MapData data) {
        this.data = Objects.requireNonNull(data);
        if (data.getRows() != HEIGHT || data.playerSpawn() == null || data.bossSpawn() == null
                || data.exitPosition() == null) {
            throw new IllegalArgumentException("MapData belum valid, cek dulu pakai MapValidator");
        }
        this.tiles = new Grid<>(HEIGHT, WIDTH);
        this.blocks = new ConcurrentHashMap<>();
        for (int r = 0; r < HEIGHT; r++) {
            for (int c = 0; c < WIDTH; c++) {
                Position pos = new Position(r, c);
                char symbol = data.getSymbol(pos);
                Optional<Block> block = BlockFactory.fromSymbol(symbol, pos);
                block.ifPresent(b -> blocks.put(pos, b));
                tiles.set(pos, block.isPresent() ? new FloorTile(pos) : createTile(symbol, pos));
            }
        }
        this.mechanism = data.type().createMechanism(tiles);
    }

    private static Tile createTile(char symbol, Position pos) {
        return switch (symbol) {
            // P, E, B cuma titik spawn, aslinya lantai biasa
            case '.', 'P', 'E', 'B' -> new FloorTile(pos);
            case ExitTile.SYMBOL -> new ExitTile(pos);
            case SwitchTile.SYMBOL -> new SwitchTile(pos);
            // semua gate mulai CLOSED, jadi 'g' juga dianggap gate biasa
            case GateTile.SYMBOL_CLOSED, GateTile.SYMBOL_OPEN -> new GateTile(pos);
            case LaserTrapTile.SYMBOL_ACTIVE -> new LaserTrapTile(pos);
            default -> throw new IllegalArgumentException("Simbol '" + symbol + "' tidak dikenal di " + pos);
        };
    }

    public MapData getMapData() {
        return data;
    }

    public MapType getType() {
        return data.type();
    }

    public int getWidth() {
        return WIDTH;
    }

    public int getHeight() {
        return HEIGHT;
    }

    public Position getPlayerSpawn() {
        return data.playerSpawn();
    }

    public List<Position> getEnemySpawns() {
        return data.enemySpawns();
    }

    public Position getBossSpawn() {
        return data.bossSpawn();
    }

    public Position getExitPosition() {
        return data.exitPosition();
    }

    public EnvironmentMechanism getMechanism() {
        return mechanism;
    }

    public boolean isInside(Position pos) {
        return tiles.isInside(pos);
    }

    public Tile getTile(Position pos) {
        return tiles.get(pos);
    }

    public <T extends Tile> List<T> getTiles(Class<T> tileType) {
        return tiles.findAll(tileType);
    }

    /** Block yang udah hancur nggak dihitung */
    public Optional<Block> getBlockAt(Position pos) {
        Block block = blocks.get(pos);
        return block != null && block.isActive() ? Optional.of(block) : Optional.empty();
    }

    /** Semua block, termasuk yang udah hancur */
    public Collection<Block> getAllBlocks() {
        return Collections.unmodifiableCollection(blocks.values());
    }

    public List<Block> getActiveBlocks() {
        return blocks.values().stream().filter(Block::isActive).toList();
    }

    public boolean isWalkable(Position pos) {
        return isInside(pos) && getTile(pos).isWalkable() && getBlockAt(pos).isEmpty();
    }

    public boolean canPlaceBomb(Position pos) {
        return isWalkable(pos);
    }

    public boolean stopsExplosion(Position pos) {
        if (!isInside(pos)) {
            return true;
        }
        return getTile(pos).stopsExplosion() || getBlockAt(pos).map(Block::stopsExplosion).orElse(false);
    }

    public List<Position> getBlastArea(Position center, int blastRange, boolean canDestroyReinforced) {
        if (!isInside(center)) {
            throw new IllegalArgumentException("Pusat ledakan di luar map: " + center);
        }
        if (blastRange < 0) {
            throw new IllegalArgumentException("blastRange tidak boleh negatif: " + blastRange);
        }
        List<Position> area = new ArrayList<>();
        area.add(center);
        for (Direction dir : Direction.values()) {
            for (int step = 1; step <= blastRange; step++) {
                Position pos = center.move(dir, step);
                if (!isInside(pos)) {
                    break;
                }
                Optional<Block> block = getBlockAt(pos);
                if (block.isPresent()) {
                    damageBlock(block.get(), canDestroyReinforced);
                    break;
                }
                if (getTile(pos).stopsExplosion()) {
                    break;
                }
                area.add(pos);
            }
        }
        return area;
    }

    private void damageBlock(Block block, boolean canDestroyReinforced) {
        if (block.hitByExplosion(canDestroyReinforced)) {
            for (BlockDestroyedListener listener : destroyListeners) {
                listener.onBlockDestroyed(block);
            }
        }
    }

    public void addBlockDestroyedListener(BlockDestroyedListener listener) {
        destroyListeners.add(Objects.requireNonNull(listener));
    }

    public void removeBlockDestroyedListener(BlockDestroyedListener listener) {
        destroyListeners.remove(listener);
    }

    public void onPlayerEnter(Position pos) {
        mechanism.onPlayerEnter(pos);
    }

    /** Dipanggil dari BombMapLoop tiap tick */
    public void update(double deltaSeconds, Predicate<Position> occupied) {
        mechanism.update(deltaSeconds, occupied);
    }

    /** true kalau target kena laser. Aman dipanggil tiap tick, cuma ngenain sekali per periode aktif */
    public boolean checkHazard(Position pos, Object target) {
        if (!isInside(pos)) {
            return false;
        }
        return getTile(pos) instanceof LaserTrapTile laser && laser.tryHit(target);
    }

    /** Balikin map ke kondisi awal (untuk Restart) */
    public void reset() {
        blocks.values().forEach(Block::restore);
        tiles.forEach((pos, tile) -> tile.reset());
        mechanism.reset();
    }

    public char getSymbolAt(Position pos) {
        Optional<Block> block = getBlockAt(pos);
        return block.isPresent() ? block.get().getSymbol() : getTile(pos).getSymbol();
    }

    /** Isinya cuma tile sama block, entitas (P, E, B, bomb, dll) ditimpa sama Renderer */
    public char[][] render() {
        char[][] layer = new char[HEIGHT][WIDTH];
        tiles.forEach((pos, tile) -> layer[pos.row()][pos.col()] = getSymbolAt(pos));
        return layer;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (char[] row : render()) {
            sb.append(row).append(System.lineSeparator());
        }
        return sb.toString();
    }
}
