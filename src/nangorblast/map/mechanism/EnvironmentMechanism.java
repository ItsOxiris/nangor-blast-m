package nangorblast.map.mechanism;

import java.util.Optional;
import java.util.function.Predicate;

import nangorblast.common.Position;

/**
 * Strategy untuk mekanisme lingkungan khusus tiap tipe map (F07.3).
 * GameMap hanya bergantung ke interface ini, jadi menambah tipe map baru
 * tidak perlu mengubah GameMap (Open/Closed Principle).
 */
public interface EnvironmentMechanism {

    /**
     * Dipanggil oleh Game Flow ketika player <b>berpindah masuk</b> ke sebuah tile
     * (bukan setiap frame selama player diam di tile itu).
     */
    void onPlayerEnter(Position position);

    /**
     * Majukan waktu mekanisme. Dipanggil di Bomb &amp; Map Loop selama state PLAYING.
     * Saat PAUSED cukup tidak dipanggil, sehingga semua timer ikut berhenti.
     *
     * @param deltaSeconds waktu yang berlalu sejak update terakhir
     * @param occupied     true jika posisi ditempati player, enemy, atau bomb
     */
    void update(double deltaSeconds, Predicate<Position> occupied);

    /** Kembalikan mekanisme ke kondisi awal map (Restart). */
    void reset();

    /** Teks singkat untuk HUD, mis. sisa waktu Switch. Kosong jika tidak ada yang perlu ditampilkan. */
    default Optional<String> getStatusText() {
        return Optional.empty();
    }

    /** Mekanisme kosong (Null Object) untuk map tanpa mekanisme khusus. */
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
