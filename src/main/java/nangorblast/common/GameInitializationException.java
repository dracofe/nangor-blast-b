package nangorblast.common;

/**
 * Dilempar saat game gagal diinisialisasi (F00): map tidak bisa dibaca atau tidak valid,
 * spawn enemy kurang, atau kondisi awal hasil inisialisasi tidak konsisten.
 * Exception asal (MapLoadException, InvalidMapException, EnemySpawnException) disimpan sebagai cause.
 */
public class GameInitializationException extends GameException {
    public GameInitializationException(String message) {
        super(message);
    }

    public GameInitializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
