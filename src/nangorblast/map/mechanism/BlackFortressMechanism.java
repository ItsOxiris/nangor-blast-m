package nangorblast.map.mechanism;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import nangorblast.common.Position;
import nangorblast.map.tile.GateTile;
import nangorblast.map.tile.LaserTrapTile;
import nangorblast.map.tile.SwitchTile;

/**
 * F07.3.5 - Black Fortress: Switch, Gate, dan Laser Trap.
 *
 * <ul>
 *   <li>Awal: semua Gate CLOSED, semua Laser Trap ACTIVE.</li>
 *   <li>Player masuk Switch: semua Gate OPEN dan semua Laser nonaktif selama 6 detik.</li>
 *   <li>Detik ke-5: Laser menampilkan peringatan selama 1 detik.</li>
 *   <li>Detik ke-6: Laser aktif kembali, Gate mulai menutup (ditunda jika masih ditempati).</li>
 *   <li>Masuk Switch lagi selama mekanisme berjalan: hitungan 6 detik diulang dari awal.</li>
 * </ul>
 */
public final class BlackFortressMechanism implements EnvironmentMechanism {
    public static final double SWITCH_DURATION = 6.0;
    public static final double WARNING_TIME = 1.0;

    private final List<GateTile> gates;
    private final List<LaserTrapTile> lasers;
    private final Set<Position> switchPositions;

    /** Sisa waktu efek Switch, 0 jika tidak sedang berjalan. Dijaga oleh lock objek ini. */
    private double remaining = 0;

    public BlackFortressMechanism(List<GateTile> gates, List<LaserTrapTile> lasers, List<SwitchTile> switches) {
        this.gates = List.copyOf(gates);
        this.lasers = List.copyOf(lasers);
        this.switchPositions = switches.stream().map(SwitchTile::getPosition).collect(Collectors.toUnmodifiableSet());
        reset();
    }

    @Override
    public synchronized void onPlayerEnter(Position position) {
        if (!switchPositions.contains(position)) {
            return;
        }
        remaining = SWITCH_DURATION;
        gates.forEach(GateTile::open);
        lasers.forEach(LaserTrapTile::deactivate);
    }

    @Override
    public synchronized void update(double deltaSeconds, Predicate<Position> occupied) {
        if (deltaSeconds < 0) {
            throw new IllegalArgumentException("deltaSeconds tidak boleh negatif: " + deltaSeconds);
        }
        if (remaining > 0) {
            remaining = Math.max(0, remaining - deltaSeconds);
            if (remaining == 0) {
                lasers.forEach(LaserTrapTile::activate);
                gates.forEach(GateTile::requestClose);
            } else if (remaining <= WARNING_TIME) {
                lasers.forEach(LaserTrapTile::warn);
            }
        }
        // Gate yang tertunda menutup dicek setiap update sampai tile-nya kosong.
        gates.forEach(gate -> gate.tryClose(occupied));
    }

    @Override
    public synchronized void reset() {
        remaining = 0;
        gates.forEach(GateTile::reset);
        lasers.forEach(LaserTrapTile::reset);
    }

    public synchronized boolean isSwitchActive() {
        return remaining > 0;
    }

    public synchronized double getRemainingSeconds() {
        return remaining;
    }

    @Override
    public synchronized Optional<String> getStatusText() {
        if (remaining > 0) {
            return Optional.of(String.format("Gate terbuka / laser mati: %.1fs", remaining));
        }
        return Optional.empty();
    }
}
