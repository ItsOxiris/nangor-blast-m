package nangorblast.map;

/**
 * Dilempar ketika file map tidak bisa dibaca atau tidak lolos validasi (F00.3).
 * Checked exception supaya pemanggil (inisialisasi game) wajib menampilkan pesan
 * kesalahan dan tidak memulai permainan.
 */
public class InvalidMapException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidMapException(String message) {
        super(message);
    }

    public InvalidMapException(String message, Throwable cause) {
        super(message, cause);
    }
}
