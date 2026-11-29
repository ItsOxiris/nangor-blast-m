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

/**
 * F07 - Map. Grid 14 x 10 berisi tile, block, titik spawn, dan pintu keluar,
 * plus mekanisme lingkungan khusus tipe map.
 *
 * <p>GameMap hanya tahu soal hal statis map. Posisi player, enemy, bomb, dan Power-Up
 * disimpan oleh Game (F00); kalau perlu, GameMap menerimanya lewat {@code Predicate<Position>}.
 *
 * <p>Thread-safety: tile dan block mengunci dirinya sendiri, koleksi block memakai
 * ConcurrentHashMap, jadi thread input, enemy, dan bomb/map boleh membaca map bersamaan.
 */
public class GameMap {
    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;

    private final MapData data;
    private final Grid<Tile> tiles;
    private final Map<Position, Block> blocks;
    private final EnvironmentMechanism mechanism;
    private final List<BlockDestroyedListener> destroyListeners = new CopyOnWriteArrayList<>();

    /**
     * Bangun map dari MapData yang sudah lolos {@link MapValidator}.
     *
     * @throws IllegalArgumentException kalau ukuran atau simbol layout tidak valid
     */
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
            // P, E, B cuma titik spawn, tile aslinya lantai biasa.
            case '.', 'P', 'E', 'B' -> new FloorTile(pos);
            case ExitTile.SYMBOL -> new ExitTile(pos);
            case SwitchTile.SYMBOL -> new SwitchTile(pos);
            // Semua Gate dimulai CLOSED, jadi 'g' di file juga dianggap gate biasa.
            case GateTile.SYMBOL_CLOSED, GateTile.SYMBOL_OPEN -> new GateTile(pos);
            case LaserTrapTile.SYMBOL_ACTIVE -> new LaserTrapTile(pos);
            default -> throw new IllegalArgumentException("Simbol '" + symbol + "' tidak dikenal di " + pos);
        };
    }

    // ------------------------------------------------------------------ getter dasar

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

    /** Semua tile bertipe tertentu, mis. {@code getTiles(GateTile.class)}. */
    public <T extends Tile> List<T> getTiles(Class<T> tileType) {
        return tiles.findAll(tileType);
    }

    /** Block yang masih aktif di posisi tersebut. */
    public Optional<Block> getBlockAt(Position pos) {
        Block block = blocks.get(pos);
        return block != null && block.isActive() ? Optional.of(block) : Optional.empty();
    }

    /** Koleksi semua block (termasuk yang sudah hancur), sesuai atribut {@code blocks} di F00.1. */
    public Collection<Block> getAllBlocks() {
        return Collections.unmodifiableCollection(blocks.values());
    }

    public List<Block> getActiveBlocks() {
        return blocks.values().stream().filter(Block::isActive).toList();
    }

    // ------------------------------------------------------------------ pergerakan

    /**
     * Apakah tile bisa diinjak dari sisi map: di dalam batas, tile-nya walkable
     * (gate terbuka), dan tidak ada block aktif. Entitas (enemy/bomb) dicek oleh pemanggil.
     */
    public boolean isWalkable(Position pos) {
        return isInside(pos) && getTile(pos).isWalkable() && getBlockAt(pos).isEmpty();
    }

    /** Bomb hanya bisa ditaruh di tile yang bisa dilalui (F02.3 dan F04.2.1). */
    public boolean canPlaceBomb(Position pos) {
        return isWalkable(pos);
    }

    // ------------------------------------------------------------------ explosion

    /** Apakah Explosion berhenti dan tidak mencakup tile ini (block aktif, gate tertutup, atau di luar map). */
    public boolean stopsExplosion(Position pos) {
        if (!isInside(pos)) {
            return true;
        }
        return getTile(pos).stopsExplosion() || getBlockAt(pos).map(Block::stopsExplosion).orElse(false);
    }

    /**
     * Hitung tile yang terkena Explosion dan hancurkan block yang memenuhi syarat (F03.2 dan F04).
     *
     * <ul>
     *   <li>Menyebar dari pusat ke 4 arah sejauh {@code blastRange}.</li>
     *   <li>Block apa pun menghentikan penyebaran dan tile-nya <b>tidak</b> ikut jadi area Explosion,
     *       meskipun block-nya hancur.</li>
     *   <li>Reinforced Block hanya hancur jika {@code canDestroyReinforced} (Pumped Bomb).</li>
     *   <li>Gate CLOSED menghentikan penyebaran, Gate OPEN dan Laser Trap dilewati.</li>
     * </ul>
     *
     * @return daftar posisi yang terkena Explosion, pusat selalu di indeks 0
     */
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

    // ------------------------------------------------------------------ mekanisme lingkungan

    /** Teruskan event "player masuk tile" ke mekanisme map (mis. Switch). */
    public void onPlayerEnter(Position pos) {
        mechanism.onPlayerEnter(pos);
    }

    /** Update mekanisme lingkungan. Dipanggil dari Bomb &amp; Map Loop. */
    public void update(double deltaSeconds, Predicate<Position> occupied) {
        mechanism.update(deltaSeconds, occupied);
    }

    /**
     * Cek hazard map pada posisi target. Mengembalikan true jika target harus kehilangan
     * 1 nyawa sekarang. Aman dipanggil setiap frame karena damage hanya sekali per periode aktif laser.
     */
    public boolean checkHazard(Position pos, Object target) {
        if (!isInside(pos)) {
            return false;
        }
        return getTile(pos) instanceof LaserTrapTile laser && laser.tryHit(target);
    }

    /** F00.4 Restart: semua block dan mekanisme kembali seperti awal. */
    public void reset() {
        blocks.values().forEach(Block::restore);
        tiles.forEach((pos, tile) -> tile.reset());
        mechanism.reset();
    }

    // ------------------------------------------------------------------ tampilan

    /** Simbol tile/block di posisi tersebut (tanpa entitas). */
    public char getSymbolAt(Position pos) {
        Optional<Block> block = getBlockAt(pos);
        return block.isPresent() ? block.get().getSymbol() : getTile(pos).getSymbol();
    }

    /**
     * Layer dasar map dalam bentuk char[][]. Renderer tinggal menimpa sel dengan simbol entitas
     * (P, E, B, bomb, '*', '!').
     */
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
