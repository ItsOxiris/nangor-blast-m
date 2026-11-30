package nangorblast.map.mechanism;

import java.util.Optional;
import java.util.function.Predicate;

import nangorblast.common.Position;

public interface EnvironmentMechanism {
    /** Dipanggil pas player pindah masuk ke tile, bukan tiap frame */
    void onPlayerEnter(Position position);

    /** Dipanggil tiap tick pas PLAYING. Pas PAUSED jangan dipanggil biar timer ikut berhenti */
    void update(double deltaSeconds, Predicate<Position> occupied);

    void reset();

    /** Teks buat HUD, misal sisa waktu Switch */
    default Optional<String> getStatusText() {
        return Optional.empty();
    }

    /** Buat map yang nggak punya mekanisme khusus */
    EnvironmentMechanism NONE = new EnvironmentMechanism() {
        @Override
        public void onPlayerEnter(Position position) {
        }

        @Override
        public void update(double deltaSeconds, Predicate<Position> occupied) {
        }

        @Override
        public void reset() {
        }
    };
}
