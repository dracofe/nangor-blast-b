package nangorblast.patterns;

import nangorblast.core.GameContext;

/**
 * Dikirim lewat {@link EventBus} setiap kali GameInitializer selesai membuat sesi baru.
 * {@code restart} bernilai true kalau sesi ini hasil restart, bukan start pertama.
 */
public final class GameInitializedEvent {
    private final GameContext context;
    private final boolean restart;

    public GameInitializedEvent(GameContext context, boolean restart) {
        this.context = context;
        this.restart = restart;
    }

    public GameContext getContext() {
        return context;
    }

    public boolean isRestart() {
        return restart;
    }
}
