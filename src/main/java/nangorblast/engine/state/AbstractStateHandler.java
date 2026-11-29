package nangorblast.engine.state;

import nangorblast.engine.GameEngine;
import nangorblast.engine.GameState;

/** Dasar semua handler: menyimpan referensi engine dan menyediakan onEnter/onExit kosong. */
public abstract class AbstractStateHandler implements GameStateHandler {
    protected final GameEngine engine;
    private final GameState state;

    protected AbstractStateHandler(GameEngine engine, GameState state) {
        this.engine = engine;
        this.state = state;
    }

    @Override
    public GameState getState() {
        return state;
    }

    @Override
    public void onEnter() {
    }

    @Override
    public void onExit() {
    }

    /** Menggeser indeks pilihan secara melingkar. */
    protected static int move(int selected, int delta, int size) {
        return ((selected + delta) % size + size) % size;
    }
}
