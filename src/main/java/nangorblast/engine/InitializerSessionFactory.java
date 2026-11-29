package nangorblast.engine;

import nangorblast.core.GameContext;
import nangorblast.core.GameInitializer;

import java.util.function.Consumer;

/**
 * Menghubungkan engine ke F00 (Person 5): permainan pertama memakai {@code initialize()}, permainan berikutnya
 * (Main Lagi atau Restart) memakai {@code restart()}. Kegagalan (GameInitializationException) diteruskan ke engine
 * yang menampilkannya di menu. {@code configurer} opsional: tempat memasang handler Person 1 ke sesi baru.
 */
public class InitializerSessionFactory implements SessionFactory {
    private final GameInitializer initializer;
    private final Consumer<ContextSession> configurer;

    public InitializerSessionFactory(GameInitializer initializer) {
        this(initializer, session -> { });
    }

    public InitializerSessionFactory(GameInitializer initializer, Consumer<ContextSession> configurer) {
        this.initializer = initializer;
        this.configurer = configurer;
    }

    @Override
    public GameSession create() {
        GameContext ctx = initializer.getCurrent() == null ? initializer.initialize() : initializer.restart();
        ContextSession session = new ContextSession(ctx);
        configurer.accept(session);
        return session;
    }
}
