package nangorblast.engine.state;

import nangorblast.core.GameContext;
import nangorblast.engine.ConcurrencyManager;
import nangorblast.engine.GameEngine;
import nangorblast.engine.GameSession;
import nangorblast.engine.GameState;
import nangorblast.engine.Updatable;
import nangorblast.input.InputAction;
import nangorblast.view.GameView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;

/**
 * Game Process (F09.3). Per tick: timer berkurang, lalu tiga bagian berjalan PARALEL dan
 * ditunggu semuanya (barrier): Player Action, Enemy Loop, Bomb and Map Loop. Setelah itu
 * dicek Game Over (F09.4); Print Map dilakukan engine.
 *
 * Kontrak penguncian: lock sesi (GameContext.getLock()) dipegang engine untuk Player Action dan Map Loop.
 * Enemy Loop tidak dibungkus karena EnemyManager (Person 3) mengunci sendiri dengan Lock yang sama.
 */
public class PlayingState extends AbstractStateHandler {
    private final List<InputAction> pending = new ArrayList<>();

    public PlayingState(GameEngine engine) {
        super(engine, GameState.PLAYING);
    }

    @Override
    public void onEnter() {
        pending.clear();
    }

    @Override
    public void onExit() {
        pending.clear();
    }

    @Override
    public void handleInput(InputAction action) {
        switch (action) {
            case PAUSE -> engine.pause();
            case UNKNOWN, CONFIRM, QUIT -> { }
            default -> pending.add(action);
        }
    }

    @Override
    public void update(double dt) {
        GameContext ctx = engine.getContext();
        GameSession session = engine.getSession();
        ConcurrencyManager concurrency = engine.getConcurrency();
        Lock lock = ctx.getLock();
        List<InputAction> actions = compress(pending);
        pending.clear();

        lock.lock();
        try {
            engine.getTimer().update(ctx, dt);
        } finally {
            lock.unlock();
        }

        concurrency.runAllAndWait(List.of(
                () -> locked(lock, () -> session.playerActions().handle(ctx, actions)),
                () -> runAll(session.enemyLoop(), ctx, dt),
                () -> locked(lock, () -> runAll(session.mapLoop(), ctx, dt))));

        engine.checkGameOver();
    }

    @Override
    public void render(GameView view) {
        view.render(engine.getContext(), engine.getSession().world());
    }

    private static void locked(Lock lock, Runnable action) {
        lock.lock();
        try {
            action.run();
        } finally {
            lock.unlock();
        }
    }

    private static void runAll(List<Updatable> updatables, GameContext ctx, double dt) {
        for (Updatable u : updatables) {
            u.update(ctx, dt);
        }
    }

    /**
     * Tahan tombol di terminal menghasilkan banyak key-repeat. Agar tidak ada antrean gerakan
     * yang terus berjalan setelah tombol dilepas, hanya gerakan TERAKHIR per tick yang dipakai.
     * Aksi lain (pasang bomb, pilih bomb, detonasi) dipertahankan semuanya, berurutan.
     */
    static List<InputAction> compress(List<InputAction> actions) {
        int lastMove = -1;
        for (int i = 0; i < actions.size(); i++) {
            if (actions.get(i).isMovement()) {
                lastMove = i;
            }
        }
        List<InputAction> out = new ArrayList<>();
        for (int i = 0; i < actions.size(); i++) {
            InputAction a = actions.get(i);
            if (!a.isMovement() || i == lastMove) {
                out.add(a);
            }
        }
        return out;
    }
}
