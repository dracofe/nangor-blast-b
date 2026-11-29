package nangorblast.engine;

import nangorblast.common.GameInitializationException;
import nangorblast.input.InputAction;
import nangorblast.input.InputHandler;
import nangorblast.engine.ScoreManager;
import nangorblast.support.FakeSession;
import nangorblast.support.FakeView;
import nangorblast.support.ScriptedKeySource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Menguji alur F09 secara deterministik: tick() dipanggil langsung, tanpa thread game-loop. */
class GameEngineFlowTest {
    private FakeView view;
    private InputHandler input;
    private ConcurrencyManager cm;
    private GameEngine engine;
    private final AtomicReference<FakeSession> last = new AtomicReference<>();
    private final AtomicBoolean failFactory = new AtomicBoolean();

    @BeforeEach
    void setUp() {
        view = new FakeView();
        input = new InputHandler(new ScriptedKeySource(false));
        cm = new ConcurrencyManager();
        SessionFactory factory = () -> {
            if (failFactory.get()) {
                throw new GameInitializationException("map rusak");
            }
            FakeSession s = new FakeSession();
            last.set(s);
            return s;
        };
        engine = new GameEngine(factory, view, input, new GameTimer(10), cm, 50);
    }

    @AfterEach
    void tearDown() {
        engine.shutdown();
    }

    private void press(InputAction... actions) {
        for (InputAction a : actions) {
            input.offer(a);
        }
        engine.tick(0.1);
    }

    private void startGame() {
        press(InputAction.CONFIRM);
        assertEquals(GameState.PLAYING, engine.getState());
    }

    @Test
    void startsInMenuAndRendersIt() {
        engine.tick(0.1);
        assertEquals(GameState.MENU, engine.getState());
        assertEquals("MENU", view.last);
    }

    @Test
    void invalidMenuKeyShowsErrorAndStaysInMenu() {
        press(InputAction.PLACE_BOMB);
        assertEquals(GameState.MENU, engine.getState());
        assertFalse(view.message.isEmpty());
    }

    @Test
    void menuNavigationWrapsAndHowToPlayReturns() {
        press(InputAction.MOVE_DOWN);
        assertEquals(1, view.selected);
        press(InputAction.CONFIRM);
        assertEquals("HELP", view.last);
        press(InputAction.CONFIRM);
        assertEquals("MENU", view.last);
        press(InputAction.MOVE_UP);
        press(InputAction.MOVE_UP);
        assertEquals(2, view.selected); // 1 -> 0 -> wrap ke 2 (Exit)
    }

    @Test
    void exitMenuOptionShutsDown() {
        press(InputAction.MOVE_UP); // wrap ke Exit
        press(InputAction.CONFIRM);
        assertTrue(view.closed || engine.getState() == GameState.MENU);
        assertTrue(cm.isShutdown());
    }

    @Test
    void startGameInitialisesTimerAndRunsAllThreeParallelGroups() {
        startGame();
        FakeSession s = last.get();
        engine.tick(1.0);
        assertEquals(9, engine.getContext().getRemainingTime());
        assertTrue(s.enemyUpdates.get() >= 1);
        assertTrue(s.mapUpdates.get() >= 1);
        assertEquals("GAME", view.last);
    }

    @Test
    void playerAndMapTasksRunWithStateLockHeld() {
        startGame();
        FakeSession s = last.get();
        press(InputAction.MOVE_UP);
        assertTrue(s.playerLockHeld);
        assertTrue(s.mapLockHeld);
        assertTrue(s.received.contains(InputAction.MOVE_UP));
        assertTrue(s.threads.stream().allMatch(n -> n.startsWith("nb-worker-")), s.threads.toString());
    }

    @Test
    void pauseFreezesTimerAndAllUpdatesThenResumes() {
        startGame();
        FakeSession s = last.get();
        engine.tick(1.0);
        int time = engine.getContext().getRemainingTime();
        int enemy = s.enemyUpdates.get();
        int map = s.mapUpdates.get();
        press(InputAction.PAUSE);
        assertEquals(GameState.PAUSED, engine.getState());
        for (int i = 0; i < 5; i++) {
            engine.tick(1.0);
        }
        assertEquals("PAUSE", view.last);
        assertEquals(time, engine.getContext().getRemainingTime());
        assertEquals(enemy, s.enemyUpdates.get());
        assertEquals(map, s.mapUpdates.get());
        press(InputAction.PAUSE);
        assertEquals(GameState.PLAYING, engine.getState());
        engine.tick(1.0);
        assertEquals(time - 1, engine.getContext().getRemainingTime());
    }

    @Test
    void pausedRestartCreatesFreshSession() {
        startGame();
        FakeSession first = last.get();
        engine.tick(3.0);
        press(InputAction.PAUSE);
        press(InputAction.MOVE_DOWN);
        press(InputAction.CONFIRM); // Restart
        assertEquals(GameState.PLAYING, engine.getState());
        assertTrue(last.get() != first);
        assertEquals(10, engine.getContext().getRemainingTime());
        assertEquals(0, engine.getContext().getScore());
    }

    @Test
    void pausedBackToMenu() {
        startGame();
        press(InputAction.PAUSE);
        press(InputAction.MOVE_UP); // wrap ke "Kembali ke Menu Utama"
        press(InputAction.CONFIRM);
        assertEquals(GameState.MENU, engine.getState());
        assertEquals("MENU", view.last);
    }

    @Test
    void timerExpiryCausesLose() {
        startGame();
        engine.tick(10.5);
        assertEquals(GameState.LOSE, engine.getState());
        assertEquals("LOSE", view.last);
    }

    @Test
    void zeroLivesCausesLoseEvenIfWinConditionAlsoTrue() {
        startGame();
        FakeSession s = last.get();
        s.world.lives = 0;
        s.defeated = true;
        s.world.atExit = true;
        engine.tick(0.1);
        assertEquals(GameState.LOSE, engine.getState());
    }

    @Test
    void winRequiresAllEnemiesDefeatedAndPlayerAtExit() {
        startGame();
        FakeSession s = last.get();
        s.defeated = true;
        engine.tick(0.1);
        assertEquals(GameState.PLAYING, engine.getState());
        s.world.atExit = true;
        s.defeated = false;
        engine.tick(0.1);
        assertEquals(GameState.PLAYING, engine.getState());
        s.defeated = true;
        engine.tick(0.1);
        assertEquals(GameState.WIN, engine.getState());
    }

    @Test
    void winAppliesBonusExactlyOnce() {
        startGame();
        FakeSession s = last.get();
        s.world.lives = 2;
        s.defeated = true;
        s.world.atExit = true;
        engine.tick(1.0); // sisa waktu 9 detik
        assertEquals(GameState.WIN, engine.getState());
        int expected = 2 * 100 + 9 * 10;
        assertEquals(expected, engine.getContext().getScore());
        for (int i = 0; i < 5; i++) {
            engine.tick(1.0);
        }
        assertEquals(expected, engine.getContext().getScore());
        assertEquals("WIN", view.last);
    }

    @Test
    void gameOverCanReplayOrReturnToMenu() {
        startGame();
        engine.tick(11);
        assertEquals(GameState.LOSE, engine.getState());
        press(InputAction.CONFIRM); // Main Lagi
        assertEquals(GameState.PLAYING, engine.getState());
        engine.tick(11);
        press(InputAction.MOVE_DOWN);
        press(InputAction.CONFIRM); // Kembali ke menu
        assertEquals(GameState.MENU, engine.getState());
    }

    @Test
    void factoryFailureKeepsMenuAndShowsMessage() {
        failFactory.set(true);
        press(InputAction.CONFIRM);
        assertEquals(GameState.MENU, engine.getState());
        assertTrue(view.message.contains("map rusak"), view.message);
        engine.tick(0.1);
        failFactory.set(false);
        press(InputAction.CONFIRM);
        assertEquals(GameState.PLAYING, engine.getState());
    }

    @Test
    void inputAfterStateChangeInSameBatchIsDiscarded() {
        startGame();
        FakeSession s = last.get();
        press(InputAction.PAUSE, InputAction.PLACE_BOMB); // bomb tidak boleh bocor ke PAUSED
        assertEquals(GameState.PAUSED, engine.getState());
        assertFalse(s.received.contains(InputAction.PLACE_BOMB));
    }

    @Test
    void quitStopsEverythingAndIsIdempotent() {
        startGame();
        press(InputAction.QUIT);
        assertTrue(cm.isShutdown());
        engine.shutdown();
        engine.tick(0.1); // tidak melempar
    }

    @Test
    void realLoopRunsAndTerminatesOnQuit() throws Exception {
        input = new InputHandler(new ScriptedKeySource(false, '\n', 'p', 'p', 3));
        engine = new GameEngine(() -> new FakeSession(), view, input,
                new GameTimer(10), new ConcurrencyManager(), 10);
        engine.start();
        engine.awaitTermination(); // Ctrl+C (3) mengakhiri
        assertTrue(view.opened);
        assertTrue(view.closed);
    }
}
