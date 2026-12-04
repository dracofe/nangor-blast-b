package nangorblast.engine;

import nangorblast.core.GameContext;
import nangorblast.engine.state.GameOverState;
import nangorblast.engine.state.GameStateHandler;
import nangorblast.engine.state.MapMakerState;
import nangorblast.engine.state.MapSelectState;
import nangorblast.engine.state.MenuState;
import nangorblast.engine.state.PausedState;
import nangorblast.engine.state.PlayingState;
import nangorblast.input.InputAction;
import nangorblast.input.InputHandler;
import nangorblast.map.MapRepository;
import nangorblast.view.GameView;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pusat alur permainan (F09). Semua perubahan GameState terjadi di thread game-loop
 * (single writer); thread input hanya mengisi antrean lewat {@link InputHandler}.
 * Seluruh ketergantungan disuntikkan lewat konstruktor (Dependency Inversion).
 */
public class GameEngine {
    private static final Logger LOG = Logger.getLogger(GameEngine.class.getName());

    private final SessionFactory sessionFactory;
    private final GameView view;
    private final InputHandler inputHandler;
    private final GameTimer timer;
    private final ConcurrencyManager concurrency;
    private final MapRepository mapRepository;
    private final Supplier<String> mapPathGetter;
    private final Consumer<String> mapPathSetter;
    private final Lock idleLock = new ReentrantLock(); // dipakai saat belum ada sesi (menu)
    private final StateMachine<GameState> machine;
    private final Map<GameState, GameStateHandler> handlers = new EnumMap<>(GameState.class);
    private final GameLoop loop;
    private final CountDownLatch terminated = new CountDownLatch(1);
    private final AtomicBoolean quitRequested = new AtomicBoolean();
    private final AtomicBoolean shutDown = new AtomicBoolean();

    private volatile GameContext context;
    private volatile GameSession session;
    private String notice = "";

    public GameEngine(SessionFactory sessionFactory, GameView view, InputHandler inputHandler,
                      GameTimer timer, ConcurrencyManager concurrency, int tickRateMs) {
        this(sessionFactory, view, inputHandler, timer, concurrency, tickRateMs,
                new MapRepository(), () -> MapRepository.DEFAULT_MAP_FILENAME, path -> { });
    }

    @SuppressWarnings("this-escape")
    public GameEngine(SessionFactory sessionFactory, GameView view, InputHandler inputHandler,
                      GameTimer timer, ConcurrencyManager concurrency, int tickRateMs,
                      MapRepository mapRepository, Supplier<String> mapPathGetter,
                      Consumer<String> mapPathSetter) {
        this.sessionFactory = sessionFactory;
        this.view = view;
        this.inputHandler = inputHandler;
        this.timer = timer;
        this.concurrency = concurrency;
        this.mapRepository = mapRepository != null ? mapRepository : new MapRepository();
        this.mapPathGetter = mapPathGetter != null ? mapPathGetter : () -> MapRepository.DEFAULT_MAP_FILENAME;
        this.mapPathSetter = mapPathSetter != null ? mapPathSetter : path -> { };
        this.machine = new StateMachine<>(GameState.class, GameState.MENU)
                .allow(GameState.MENU, GameState.PLAYING, GameState.MAP_SELECT, GameState.MAP_MAKER)
                .allow(GameState.MAP_SELECT, GameState.MENU, GameState.PLAYING)
                .allow(GameState.MAP_MAKER, GameState.MENU, GameState.PLAYING)
                .allow(GameState.PLAYING, GameState.PAUSED, GameState.WIN, GameState.LOSE)
                .allow(GameState.PAUSED, GameState.PLAYING, GameState.MENU)
                .allow(GameState.WIN, GameState.PLAYING, GameState.MENU)
                .allow(GameState.LOSE, GameState.PLAYING, GameState.MENU);
        handlers.put(GameState.MENU, new MenuState(this));
        handlers.put(GameState.MAP_SELECT, new MapSelectState(this));
        handlers.put(GameState.MAP_MAKER, new MapMakerState(this));
        handlers.put(GameState.PLAYING, new PlayingState(this));
        handlers.put(GameState.PAUSED, new PausedState(this));
        handlers.put(GameState.WIN, new GameOverState(this, GameState.WIN));
        handlers.put(GameState.LOSE, new GameOverState(this, GameState.LOSE));
        this.loop = new GameLoop(tickRateMs, this::tick, this::shutdown);
    }

    // ------------------------------------------------------------ siklus hidup

    /** Membuka tampilan dan input, lalu menjalankan game loop di thread sendiri. */
    public void start() {
        view.open();
        try {
            inputHandler.start();
        } catch (RuntimeException e) {
            view.close();
            throw e;
        }
        handlers.get(machine.current()).onEnter();
        loop.start();
    }

    /** Menunggu sampai engine berhenti (dipakai thread main). */
    public void awaitTermination() throws InterruptedException {
        terminated.await();
    }

    /** Berhenti dengan bersih; aman dipanggil berulang dari thread mana pun. */
    public void shutdown() {
        if (!shutDown.compareAndSet(false, true)) {
            return;
        }
        loop.stop();
        inputHandler.stop();
        concurrency.shutdown();
        view.close();
        terminated.countDown();
    }

    public void requestQuit() {
        quitRequested.set(true);
    }

    // ------------------------------------------------------------ satu tick

    /** Satu siklus: input, update state aktif, lalu render. Dipanggil game loop; public agar bisa diuji. */
    public void tick(double deltaSeconds) {
        if (shutDown.get()) {
            return;
        }
        List<InputAction> actions = inputHandler.drain();
        if (actions.contains(InputAction.QUIT)) {
            requestQuit();
        }
        if (!quitRequested.get()) {
            for (InputAction action : actions) {
                GameState before = machine.current();
                handler().handleInput(action);
                if (quitRequested.get() || machine.current() != before) {
                    break; // sisa input di batch ini dibuang agar tidak "bocor" ke state baru
                }
            }
        }
        if (!quitRequested.get()) {
            handler().update(deltaSeconds);
        }
        if (quitRequested.get()) {
            shutdown();
            return;
        }
        Lock lock = getLock();
        lock.lock();
        try {
            handler().render(view);
        } finally {
            lock.unlock();
        }
    }

    private GameStateHandler handler() {
        return handlers.get(machine.current());
    }

    // ------------------------------------------------------------ perpindahan state

    /** Memindahkan state sesuai tabel transisi. @throws nangorblast.common.InvalidStateTransitionException */
    public void changeState(GameState target) {
        GameState from = machine.transitionTo(target);
        handlers.get(from).onExit();
        handlers.get(target).onEnter();
        LOG.fine(() -> "State " + from + " -> " + target);
    }

    public void pause() {
        changeState(GameState.PAUSED);
    }

    public void resume() {
        changeState(GameState.PLAYING);
    }

    public void backToMenu() {
        context = null;
        session = null;
        changeState(GameState.MENU);
    }

    public void openMapSelect() {
        changeState(GameState.MAP_SELECT);
    }

    public void openMapMaker() {
        changeState(GameState.MAP_MAKER);
    }

    public void selectMapPath(String mapPath) {
        mapPathSetter.accept(mapPath);
    }

    public String getActiveMapPath() {
        return mapPathGetter.get();
    }

    public MapRepository getMapRepository() {
        return mapRepository;
    }

    /**
     * Memulai permainan baru (F00): membuat sesi, mereset score dan timer, mengosongkan antrean input,
     * lalu masuk PLAYING. Jika inisialisasi gagal (mis. map tidak valid) permainan tidak dimulai.
     * @return true jika berhasil
     */
    public boolean startNewGame() {
        GameSession fresh;
        try {
            fresh = sessionFactory.create();
        } catch (RuntimeException e) { // termasuk GameInitializationException dari GameInitializer
            LOG.log(Level.WARNING, "Inisialisasi permainan gagal", e);
            notice = "Gagal memulai permainan: " + e.getMessage();
            return false;
        }
        GameContext ctx = fresh.context();
        ctx.getScoreManager().reset(ctx);
        timer.reset(ctx);
        inputHandler.clear();
        session = fresh;
        context = ctx;
        changeState(GameState.PLAYING);
        return true;
    }

    /** Restart (F00.4): semua kembali ke kondisi awal lewat sesi baru. */
    public boolean restart() {
        return startNewGame();
    }

    /**
     * Pemeriksaan Game Over setelah tiap siklus (F09.4). LOSE didahulukan: nyawa 0 atau timer 0.
     * WIN: semua enemy dan boss kalah dan player di pintu keluar; bonus score hanya diberikan di sini.
     */
    public void checkGameOver() {
        GameContext ctx = context;
        GameSession s = session;
        if (machine.current() != GameState.PLAYING || ctx == null || s == null) {
            return;
        }
        Lock lock = ctx.getLock();
        lock.lock();
        try {
            int lives = s.world().playerLives();
            if (lives <= 0 || timer.isExpired(ctx)) {
                changeState(GameState.LOSE);
            } else if (s.allEnemiesDefeated() && s.world().playerAtExit()) {
                changeState(GameState.WIN);
                ctx.getScoreManager().applyWinBonus(ctx, lives);
            }
        } finally {
            lock.unlock();
        }
    }

    /** Pesan error sekali-baca untuk ditampilkan di menu. */
    public String consumeNotice() {
        String n = notice;
        notice = "";
        return n;
    }

    // ------------------------------------------------------------ akses

    public GameState getState() {
        return machine.current();
    }

    public GameContext getContext() {
        return context;
    }

    public GameSession getSession() {
        return session;
    }

    public GameTimer getTimer() {
        return timer;
    }

    /** ScoreManager milik sesi yang sedang berjalan (null di menu). */
    public ScoreManager getScoreManager() {
        GameContext ctx = context;
        return ctx == null ? null : ctx.getScoreManager();
    }

    /** Lock bersama sesi aktif (GameContext.getLock()); sebelum ada sesi memakai lock cadangan. */
    public Lock getLock() {
        GameContext ctx = context;
        return ctx == null ? idleLock : ctx.getLock();
    }

    public ConcurrencyManager getConcurrency() {
        return concurrency;
    }

    public InputHandler getInputHandler() {
        return inputHandler;
    }
}
