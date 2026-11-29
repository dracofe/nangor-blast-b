package nangorblast.support;

import nangorblast.core.GameContext;
import nangorblast.engine.GameSession;
import nangorblast.engine.PlayerActionHandler;
import nangorblast.engine.Updatable;
import nangorblast.input.InputAction;
import nangorblast.view.WorldView;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/** Sesi palsu: mencatat siapa dipanggil, di thread apa, dan apakah lock dipegang. */
public class FakeSession implements GameSession {
    public final GameContext ctx = Ctx.make();
    public final FakeWorld world = new FakeWorld();
        public volatile boolean defeated;
    public final AtomicInteger enemyUpdates = new AtomicInteger();
    public final AtomicInteger mapUpdates = new AtomicInteger();
    public final List<InputAction> received = new CopyOnWriteArrayList<>();
    public volatile boolean playerLockHeld;
    public volatile boolean mapLockHeld;
    public final Set<String> threads = ConcurrentHashMap.newKeySet();

    public FakeSession() {
    }

    @Override public GameContext context() { return ctx; }
    @Override public WorldView world() { return world; }
    @Override public boolean allEnemiesDefeated() { return defeated; }

    @Override
    public PlayerActionHandler playerActions() {
        return (c, actions) -> {
            received.addAll(actions);
            playerLockHeld = held();
            threads.add(Thread.currentThread().getName());
        };
    }

    @Override
    public List<Updatable> enemyLoop() {
        return List.of((c, dt) -> {
            enemyUpdates.incrementAndGet();
            threads.add(Thread.currentThread().getName());
        });
    }

    @Override
    public List<Updatable> mapLoop() {
        return List.of((c, dt) -> {
            mapUpdates.incrementAndGet();
            mapLockHeld = held();
            threads.add(Thread.currentThread().getName());
        });
    }

    private boolean held() {
        return ((ReentrantLock) ctx.getLock()).isHeldByCurrentThread();
    }
}
