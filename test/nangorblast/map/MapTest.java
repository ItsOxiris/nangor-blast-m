package nangorblast.map;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import nangorblast.block.Block;
import nangorblast.block.DestructibleBlock;
import nangorblast.block.IndestructibleBlock;
import nangorblast.block.ReinforcedBlock;
import nangorblast.common.Position;
import nangorblast.map.mechanism.BlackFortressMechanism;
import nangorblast.map.tile.GateState;
import nangorblast.map.tile.GateTile;
import nangorblast.map.tile.LaserState;
import nangorblast.map.tile.LaserTrapTile;

/**
 * Tes F04 + F07 tanpa library. Jalankan dari root repo:
 * javac -d bin-test src/**.java test/**.java, lalu java -cp bin-test nangorblast.map.MapTest
 */
public class MapTest {
    private static int passed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        run("load Black Fortress", MapTest::loadsBlackFortress);
        run("block rules", MapTest::blockRules);
        run("explosion stops at blocks", MapTest::explosionStopsAtBlocks);
        run("reinforced only by pumped", MapTest::reinforcedOnlyByPumped);
        run("gate closed stops explosion, open lets through", MapTest::gateAndExplosion);
        run("switch timeline", MapTest::switchTimeline);
        run("switch re-trigger resets timer", MapTest::switchRetrigger);
        run("gate close deferred while occupied", MapTest::gateDeferredClose);
        run("laser hits once per period", MapTest::laserOncePerPeriod);
        run("reset restores map", MapTest::resetRestores);
        run("validation errors", MapTest::validationErrors);
        run("concurrent explosions destroy once", MapTest::concurrentDestroyOnce);

        System.out.println();
        System.out.println(passed + " passed, " + failures.size() + " failed");
        failures.forEach(f -> System.out.println("  FAIL " + f));
        if (!failures.isEmpty()) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------ tests

    static void loadsBlackFortress() throws Exception {
        GameMap map = load();
        check(map.getPlayerSpawn().equals(p(2, 2)), "player spawn");
        check(map.getBossSpawn().equals(p(8, 10)), "boss spawn");
        check(map.getExitPosition().equals(p(2, 13)), "exit");
        check(map.getEnemySpawns().size() == 5, "5 enemy spawns");
        check(map.getTiles(GateTile.class).size() == 2, "2 gates");
        check(map.getTiles(LaserTrapTile.class).size() == 3, "3 lasers");
        check(map.toString().startsWith("##############"), "render first row");
        check(new String(map.render()[1]).equals("#...D...L...X#"), "render hides P spawn");
        check(map.getMapData().getSymbol(p(2, 2)) == 'P', "MapData keeps raw layout");
        check(map.getType() == MapType.BLACK_FORTRESS, "type");
        System.out.print(map);
    }

    static void blockRules() throws Exception {
        GameMap map = load();
        check(!map.isWalkable(p(1, 1)), "wall not walkable");
        check(!map.isWalkable(p(2, 5)), "destructible not walkable");
        check(!map.canPlaceBomb(p(1, 1)), "no bomb on wall");
        check(map.isWalkable(p(2, 3)), "floor walkable");
        check(!map.isWalkable(p(4, 8)), "closed gate not walkable");
        check(map.isWalkable(p(2, 9)), "laser tile walkable");
        check(!map.isWalkable(p(-1, 0)), "outside not walkable");
    }

    static void explosionStopsAtBlocks() throws Exception {
        GameMap map = load();
        // Bomb di (2,3), range 3. Kanan: (2,4) lalu D di (2,5) hancur, tile D tidak ikut area.
        List<Position> area = map.getBlastArea(p(2, 3), 3, false);
        check(area.get(0).equals(p(2, 3)), "center first");
        check(area.contains(p(2, 4)), "right 1");
        check(!area.contains(p(2, 5)), "destroyed D tile excluded");
        check(!area.contains(p(2, 6)), "stops after D");
        check(map.getBlockAt(p(2, 5)).isEmpty(), "D destroyed");
        check(map.isWalkable(p(2, 5)), "D tile walkable after destroy");
        check(!area.contains(p(1, 3)), "wall tile excluded");
        check(area.contains(p(2, 2)), "left 1");
        check(!area.contains(p(2, 1)), "left wall excluded");
        // Laser tidak menghalangi: dari (2,7) ke kanan lewat L di (2,9).
        List<Position> through = map.getBlastArea(p(2, 7), 3, false);
        check(through.contains(p(2, 9)) && through.contains(p(2, 10)), "laser passes explosion");
    }

    static void reinforcedOnlyByPumped() throws Exception {
        GameMap map = build(withReplacement(p(2, 5), 'R'));
        check(map.getBlockAt(p(2, 5)).orElseThrow() instanceof ReinforcedBlock, "R parsed");
        List<Position> normal = map.getBlastArea(p(2, 3), 3, false);
        check(!normal.contains(p(2, 5)) && map.getBlockAt(p(2, 5)).isPresent(), "normal bomb fails on R");
        List<Position> pumped = map.getBlastArea(p(2, 3), 5, true);
        check(!pumped.contains(p(2, 5)) && !pumped.contains(p(2, 6)), "pumped still stops at R");
        check(map.getBlockAt(p(2, 5)).isEmpty(), "pumped destroys R");
        Block wall = new IndestructibleBlock(p(0, 0));
        check(!wall.hitByExplosion(true), "indestructible never destroyed");
    }

    static void gateAndExplosion() throws Exception {
        GameMap map = load();
        // Gate (4,8). Bomb di (4,6), range 4 ke kanan.
        List<Position> closed = map.getBlastArea(p(4, 6), 4, false);
        check(closed.contains(p(4, 7)) && !closed.contains(p(4, 8)) && !closed.contains(p(4, 9)), "closed gate stops");
        map.onPlayerEnter(p(4, 5)); // switch
        List<Position> open = map.getBlastArea(p(4, 6), 4, false);
        check(open.contains(p(4, 8)) && open.contains(p(4, 9)), "open gate passes");
    }

    static void switchTimeline() throws Exception {
        GameMap map = load();
        GateTile gate = gateAt(map, p(4, 8));
        LaserTrapTile laser = (LaserTrapTile) map.getTile(p(2, 9));
        check(gate.getState() == GateState.CLOSED && laser.getState() == LaserState.ACTIVE, "initial");
        map.onPlayerEnter(p(2, 3)); // bukan switch
        check(gate.getState() == GateState.CLOSED, "non-switch tile does nothing");
        map.onPlayerEnter(p(8, 5)); // switch bawah
        check(gate.getState() == GateState.OPEN && laser.getState() == LaserState.INACTIVE, "switch opens");
        tick(map, 4.9);
        check(laser.getState() == LaserState.INACTIVE, "still inactive at 4.9s");
        tick(map, 0.2);
        check(laser.getState() == LaserState.WARNING && laser.getSymbol() == '!', "warning at 5.1s");
        tick(map, 1.0);
        check(laser.getState() == LaserState.ACTIVE, "active at 6.1s");
        check(gate.getState() == GateState.CLOSED, "gate closed at 6.1s");
        check(map.getMechanism().getStatusText().isEmpty(), "no status after end");
    }

    static void switchRetrigger() throws Exception {
        GameMap map = load();
        BlackFortressMechanism mech = (BlackFortressMechanism) map.getMechanism();
        map.onPlayerEnter(p(4, 5));
        tick(map, 5.5);
        map.onPlayerEnter(p(4, 5));
        check(Math.abs(mech.getRemainingSeconds() - 6.0) < 1e-9, "timer reset to 6");
        LaserTrapTile laser = (LaserTrapTile) map.getTile(p(2, 9));
        check(laser.getState() == LaserState.INACTIVE, "warning cancelled");
        tick(map, 5.5);
        check(gateAt(map, p(8, 8)).getState() == GateState.OPEN, "still open 11s after first trigger");
    }

    static void gateDeferredClose() throws Exception {
        GameMap map = load();
        GateTile gate = gateAt(map, p(8, 8));
        map.onPlayerEnter(p(8, 5));
        Set<Position> occupied = Set.of(p(8, 8));
        map.update(6.5, occupied::contains);
        check(gate.getState() == GateState.OPEN && gate.isClosePending(), "close deferred while occupied");
        map.update(0.1, pos -> false);
        check(gate.getState() == GateState.CLOSED, "closes once empty");
    }

    static void laserOncePerPeriod() throws Exception {
        GameMap map = load();
        Object player = new Object();
        Position laserPos = p(2, 9);
        check(map.checkHazard(laserPos, player), "first hit");
        check(!map.checkHazard(laserPos, player), "no second hit same period");
        check(map.checkHazard(p(4, 11), player), "other laser hits separately");
        check(!map.checkHazard(p(2, 8), player), "floor no hazard");
        map.onPlayerEnter(p(4, 5));
        check(!map.checkHazard(laserPos, player), "inactive no hit");
        tick(map, 6.1);
        check(map.checkHazard(laserPos, player), "new period hits again");
    }

    static void resetRestores() throws Exception {
        GameMap map = load();
        map.getBlastArea(p(2, 3), 3, false);
        map.onPlayerEnter(p(4, 5));
        map.reset();
        check(map.getBlockAt(p(2, 5)).orElseThrow() instanceof DestructibleBlock, "block restored");
        check(gateAt(map, p(4, 8)).getState() == GateState.CLOSED, "gate restored");
        check(((LaserTrapTile) map.getTile(p(2, 9))).isActive(), "laser restored");
        check(map.getMechanism().getStatusText().isEmpty(), "timer restored");
    }

    static void validationErrors() throws Exception {
        expectInvalid(withReplacement(p(2, 2), '.'), "Player");
        expectInvalid(withReplacement(p(3, 12), '.'), "Normal Enemy");
        expectInvalid(withReplacement(p(2, 13), '.'), "pintu keluar");
        expectInvalid(withReplacement(p(2, 3), 'W'), "tidak dikenal");
        List<String> shortRow = baseLines();
        shortRow.set(3, "#.E.S..G..L.#");
        expectInvalid(shortRow, "14 karakter");
        // Kurung exit dengan tembok -> tidak bisa dicapai.
        List<String> boxed = withReplacement(p(2, 12), '#');
        boxed = replace(boxed, p(3, 13), '#');
        expectInvalid(boxed, "pintu keluar");
        List<String> noSwitch = replace(withReplacement(p(4, 5), '.'), p(8, 5), '.');
        expectInvalid(noSwitch, "tidak memiliki Switch");
        List<String> nineRows = baseLines();
        nineRows.remove(5);
        expectInvalid(nineRows, "10 baris");
        expectInvalid(withReplacement(p(5, 6), 'P'), "Player");
        try {
            new GameMap(new MapLoader().parse(List.of("#")));
            check(false, "GameMap must reject unvalidated data");
        } catch (IllegalArgumentException e) {
            check(true, "");
        }
        try {
            new MapLoader().load("tidak-ada.txt");
            check(false, "missing file should throw");
        } catch (InvalidMapException e) {
            check(e.getMessage().contains("Gagal membaca"), "missing file message");
        }
    }

    static void concurrentDestroyOnce() throws Exception {
        for (int round = 0; round < 50; round++) {
            GameMap map = load();
            java.util.concurrent.atomic.AtomicInteger destroyed = new java.util.concurrent.atomic.AtomicInteger();
            map.addBlockDestroyedListener(b -> {
                if (b.getPosition().equals(p(2, 5))) {
                    destroyed.incrementAndGet();
                }
            });
            Thread a = new Thread(() -> map.getBlastArea(p(2, 3), 3, false));
            Thread b = new Thread(() -> map.getBlastArea(p(2, 7), 3, false));
            a.start();
            b.start();
            a.join();
            b.join();
            check(destroyed.get() == 1, "block destroyed exactly once (round " + round + ")");
        }
    }

    // ------------------------------------------------------------------ helpers

    /** Alur sama seperti GameInitializer: load -> validate -> new GameMap. */
    static GameMap load() throws InvalidMapException {
        MapData data = new MapLoader().load(MapLoader.DEFAULT_MAP);
        new MapValidator().validate(data);
        return new GameMap(data);
    }

    static GameMap build(List<String> lines) throws InvalidMapException {
        MapData data = new MapLoader().parse(lines);
        new MapValidator().validate(data);
        return new GameMap(data);
    }

    static List<String> baseLines() throws Exception {
        return new ArrayList<>(java.nio.file.Files.readAllLines(Path.of(MapLoader.DEFAULT_MAP)).stream()
                .filter(l -> !l.isBlank() && !l.startsWith(";")).toList());
    }

    static List<String> withReplacement(Position pos, char symbol) throws Exception {
        return replace(baseLines(), pos, symbol);
    }

    static List<String> replace(List<String> lines, Position pos, char symbol) {
        List<String> copy = new ArrayList<>(lines);
        char[] row = copy.get(pos.row()).toCharArray();
        row[pos.col()] = symbol;
        copy.set(pos.row(), new String(row));
        return copy;
    }

    static void expectInvalid(List<String> lines, String messagePart) {
        try {
            build(lines);
            check(false, "expected InvalidMapException containing '" + messagePart + "'");
        } catch (InvalidMapException e) {
            check(e.getMessage().contains(messagePart), "message '" + e.getMessage() + "' contains '" + messagePart + "'");
        }
    }

    static GateTile gateAt(GameMap map, Position pos) {
        return (GateTile) map.getTile(pos);
    }

    static void tick(GameMap map, double seconds) {
        map.update(seconds, pos -> false);
    }

    /** Posisi gaya spesifikasi (baris, kolom mulai dari 1) ke Position (mulai dari 0). */
    static Position p(int row1, int col1) {
        return new Position(row1 - 1, col1 - 1);
    }

    interface TestBody {
        void run() throws Exception;
    }

    static void run(String name, TestBody body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS " + name);
        } catch (AssertionError | Exception e) {
            failures.add(name + ": " + e);
            System.out.println("FAIL " + name + ": " + e);
        }
    }

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
