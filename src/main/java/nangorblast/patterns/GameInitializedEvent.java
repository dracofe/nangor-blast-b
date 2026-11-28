package nangorblast.patterns;

import nangorblast.core.GameContext;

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
