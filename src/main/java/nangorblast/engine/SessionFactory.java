package nangorblast.engine;

/**
 * Membuat sesi baru (F00 Inisialisasi dan Restart). Implementasi bawaan: {@link InitializerSessionFactory},
 * yang membungkus GameInitializer milik Person 5. Dipisah lewat interface supaya engine bisa diuji
 * tanpa map dan file config (Dependency Inversion).
 *
 * Kegagalan inisialisasi dilaporkan lewat exception unchecked (mis. GameInitializationException).
 */
@FunctionalInterface
public interface SessionFactory {
    GameSession create();
}
