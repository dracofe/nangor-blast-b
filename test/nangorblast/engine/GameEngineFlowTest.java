package nangorblast.engine;

import nangorblast.common.GameInitializationException;
import nangorblast.engine.state.MapMakerState;
import nangorblast.engine.state.MenuOption;
import nangorblast.input.InputAction;
import nangorblast.input.InputHandler;
import nangorblast.map.MapRepository;
import nangorblast.support.FakeSession;
import nangorblast.support.FakeView;
import nangorblast.support.ScriptedKeySource;
import nangorblast.view.MapEditorSnapshot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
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
        assertEquals(MenuOption.EXIT.ordinal(), view.selected); // 1 -> 0 -> wrap ke Exit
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

    @Test
    void mapMakerValidatesBlocksInvalidSaveAndSavesValidMap(@TempDir Path tempDir) throws Exception {
        AtomicReference<String> activePath = new AtomicReference<>("config/maps/default-map.txt");
        GameEngine editorEngine = new GameEngine(
                () -> new FakeSession(),
                view,
                input,
                new GameTimer(10),
                new ConcurrencyManager(),
                50,
                new MapRepository(tempDir),
                activePath::get,
                activePath::set);
        try {
            // Navigate from MENU to MAP_MAKER (index 3)
            for (int i = 0; i < MenuOption.MAP_MAKER.ordinal(); i++) {
                input.offer(InputAction.MOVE_DOWN);
            }
            input.offer(InputAction.CONFIRM);
            editorEngine.tick(0.1);
            assertEquals(GameState.MAP_MAKER, editorEngine.getState());
            assertEquals("MAP_MAKER", view.last);

            // Attempting to save an empty map is blocked with validation errors
            input.offer(InputAction.SAVE_MAP);
            editorEngine.tick(0.1);
            assertEquals(MapEditorSnapshot.Mode.EDIT, view.lastEditor.mode());
            assertFalse(view.lastEditor.valid());
            assertFalse(view.lastEditor.messages().isEmpty());

            // Helper to select a specific tool
            // Place P at (1,1), r at (2,1), 5x E at (4..8, 1), B at (11,8), X at (12,8)
            selectTool(editorEngine, MapMakerState.Tool.PLAYER);
            input.offer(InputAction.CONFIRM); // (1,1)
            input.offer(InputAction.MOVE_RIGHT);
            selectTool(editorEngine, MapMakerState.Tool.POWERUP_REMOTE);
            input.offer(InputAction.CONFIRM); // (2,1)

            selectTool(editorEngine, MapMakerState.Tool.ENEMY);
            for (int x = 3; x <= 7; x++) {
                input.offer(InputAction.MOVE_RIGHT);
                input.offer(InputAction.CONFIRM);
            }
            // Move to (11, 8) for Boss
            for (int x = 7; x < 11; x++) input.offer(InputAction.MOVE_RIGHT);
            for (int y = 1; y < 8; y++) input.offer(InputAction.MOVE_DOWN);
            selectTool(editorEngine, MapMakerState.Tool.BOSS);
            input.offer(InputAction.CONFIRM);
            // Move to (12, 8) for Exit
            input.offer(InputAction.MOVE_RIGHT);
            selectTool(editorEngine, MapMakerState.Tool.EXIT);
            input.offer(InputAction.CONFIRM);

            input.offer(InputAction.VALIDATE_MAP);
            editorEngine.tick(0.1);
            assertTrue(view.lastEditor.valid(), view.lastEditor.messages().toString());

            // Save map
            input.offer(InputAction.SAVE_MAP);
            editorEngine.tick(0.1);
            assertEquals(MapEditorSnapshot.Mode.SAVE_PROMPT, view.lastEditor.mode());
            input.offer(InputAction.CONFIRM);
            editorEngine.tick(0.1);
            assertEquals(MapEditorSnapshot.Mode.EDIT, view.lastEditor.mode());
            assertTrue(Files.exists(Path.of(activePath.get())));

            input.offer(InputAction.BACK);
            editorEngine.tick(0.1);
            assertEquals(GameState.MENU, editorEngine.getState());
        } finally {
            editorEngine.shutdown();
        }
    }

    @Test
    void mapSelectRejectsInvalidMapAndStartsValidMap(@TempDir Path tempDir) throws Exception {
        Files.writeString(tempDir.resolve("a-invalid.txt"), "###\n#P#\n###");
        Files.writeString(tempDir.resolve("b-valid.txt"), nangorblast.TestMaps.VALID);

        AtomicReference<String> activePath = new AtomicReference<>("config/maps/default-map.txt");
        GameEngine selectEngine = new GameEngine(
                () -> new FakeSession(),
                view,
                input,
                new GameTimer(10),
                new ConcurrencyManager(),
                50,
                new MapRepository(tempDir),
                activePath::get,
                activePath::set);
        try {
            for (int i = 0; i < MenuOption.SELECT_MAP.ordinal(); i++) {
                input.offer(InputAction.MOVE_DOWN);
            }
            input.offer(InputAction.CONFIRM);
            selectEngine.tick(0.1);
            assertEquals(GameState.MAP_SELECT, selectEngine.getState());
            assertEquals("MAP_SELECT", view.last);

            // First entry is a-invalid.txt -> blocked
            input.offer(InputAction.CONFIRM);
            selectEngine.tick(0.1);
            assertEquals(GameState.MAP_SELECT, selectEngine.getState());
            assertFalse(view.message.isEmpty());

            // Move to b-valid.txt -> starts game and updates active path
            input.offer(InputAction.MOVE_DOWN);
            input.offer(InputAction.CONFIRM);
            selectEngine.tick(0.1);
            assertEquals(GameState.PLAYING, selectEngine.getState());
            assertTrue(activePath.get().endsWith("b-valid.txt"));
        } finally {
            selectEngine.shutdown();
        }
    }

    private void selectTool(GameEngine targetEngine, MapMakerState.Tool targetTool) {
        targetEngine.tick(0.05);
        int current = view.lastEditor.selectedToolIndex();
        int total = MapMakerState.Tool.values().length;
        int steps = (targetTool.ordinal() - current + total) % total;
        for (int i = 0; i < steps; i++) {
            input.offer(InputAction.TOOL_NEXT);
        }
    }
}
