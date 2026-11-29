package nangorblast.map;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Membaca file map teks (legenda F07.2) menjadi {@link MapData}.
 * Baris kosong dan baris yang diawali ';' diabaikan (untuk komentar).
 *
 * <p>Loader cuma membaca; pengecekan isi map dilakukan {@link MapValidator}.
 */
public class MapLoader {
    public static final String DEFAULT_MAP = "config/maps/black_fortress.txt";

    private final MapType type;

    /** Loader untuk tipe map kelompok M (Black Fortress). */
    public MapLoader() {
        this(MapType.BLACK_FORTRESS);
    }

    public MapLoader(MapType type) {
        this.type = Objects.requireNonNull(type);
    }

    public MapData load(String path) throws InvalidMapException {
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
        } catch (IOException | InvalidPathException e) {
            throw new InvalidMapException("Gagal membaca file map '" + path + "': " + e.getMessage(), e);
        }
        return parse(lines);
    }

    /** Ubah isi file (per baris) menjadi MapData. Dipisah dari {@link #load} supaya gampang dites. */
    public MapData parse(List<String> rawLines) {
        List<String> layout = new ArrayList<>();
        for (String line : rawLines) {
            String row = parseLine(line);
            if (row != null) {
                layout.add(row);
            }
        }
        return MapData.fromLayout(type, layout);
    }

    /** null kalau baris kosong atau komentar. */
    private String parseLine(String line) {
        String trimmed = line.strip();
        return trimmed.isEmpty() || trimmed.startsWith(";") ? null : trimmed;
    }
}
