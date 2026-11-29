package nangorblast.engine;

import nangorblast.TestMaps;
import nangorblast.common.GameInitializationException;
import nangorblast.common.Position;
import nangorblast.core.GameConfig;
import nangorblast.core.GameContext;
import nangorblast.core.GameInitializer;
import nangorblast.enemy.Enemy;
import nangorblast.input.InputAction;
import nangorblast.input.InputHandler;
import nangorblast.support.FakeView;
import nangorblast.support.ScriptedKeySource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Menguji engine bersama kode ASLI teman-teman: GameInitializer, GameMap, EnemyManager, Player. */
class EngineIntegrationTest {
    @TempDir
    Path dir;

    private FakeView view;
    private InputHandler input;
    private GameEngine engine;

    private GameEngine engineFor(String mapText, String props) throws IOException {
        GameConfig config = GameConfig.load(TestMaps.writeConfig(dir, mapText, props).toString());
        view = new FakeView();
        input = new InputHandler(new ScriptedKeySource(false));
        engine = new GameEngine(new InitializerSessionFactory(new GameInitializer(config)), view, input,
                new GameTimer(config.getTimeLimitSec()), new ConcurrencyManager(), 50);
        return engine;
    }

    @AfterEach
    void tearDown() {
        if (engine != null) {
            engine.shutdown();
        }
    }

    private void press(InputAction... actions) {
        for (InputAction a : actions) {
            input.offer(a);
        }
        engine.tick(0.1);
    }

    @Test
    void startGameBuildsRealContextAndRendersMap() throws IOException {
        engineFor(TestMaps.VALID, "game.timeLimitSec=60\n");
        press(InputAction.CONFIRM);
        assertEquals(GameState.PLAYING, engine.getState());
        GameContext ctx = engine.getContext();
        assertNotNull(ctx.getEnemyManager());
        assertEquals(GameInitializer.EXPECTED_ENEMY_COUNT, ctx.getEnemies().size());
        assertEquals(60, ctx.getRemainingTime());
        engine.tick(1.0);
        assertEquals("GAME", view.last);
    }

    @Test
    void playerMovesOnRealMapAndEnemyLoopRunsWithSharedLock() throws IOException {
        engineFor(TestMaps.VALID, "");
        press(InputAction.CONFIRM);
        GameContext ctx = engine.getContext();
        Position start = ctx.getPlayer().getPosition();
        press(InputAction.MOVE_DOWN); // (1,1) -> (1,2) walkable '.'
        assertEquals(start.move(0, 1), ctx.getPlayer().getPosition());
        assertTrue(ctx.getMap().getTile(ctx.getPlayer().getPosition()).hasPlayer());
        assertFalse(ctx.getMap().getTile(start).hasPlayer());
        press(InputAction.MOVE_LEFT); // dinding '#'
        assertEquals(start.move(0, 1), ctx.getPlayer().getPosition());
    }

    @Test
    void worldViewShowsPlayerAndEnemiesWithPriority() throws IOException {
        engineFor(TestMaps.VALID, "");
        press(InputAction.CONFIRM);
        WorldViewProbe probe = new WorldViewProbe(engine);
        assertEquals('P', probe.symbolAt(1, 1));
        assertEquals('#', probe.symbolAt(0, 0));
        long enemies = probe.countSymbol('E');
        assertEquals(GameInitializer.EXPECTED_ENEMY_COUNT - 1, enemies);
        assertEquals(1, probe.countSymbol('B'));
    }

    @Test
    void winWhenAllEnemiesDefeatedAndPlayerReachesExit() throws IOException {
        engineFor(TestMaps.VALID, "game.timeLimitSec=100\n");
        press(InputAction.CONFIRM);
        GameContext ctx = engine.getContext();
        for (Enemy e : ctx.getEnemies()) {
            e.setActive(false);
        }
        engine.tick(0.1);
        assertEquals(GameState.PLAYING, engine.getState()); // belum di pintu keluar
        Position exit = ctx.getMap().getExitPosition();
        ctx.getPlayer().setPosition(exit);
        engine.tick(1.0);
        assertEquals(GameState.WIN, engine.getState());
        int lives = ctx.getPlayer().getLives();
        int time = ctx.getRemainingTime();
        assertEquals(lives * 100 + time * 10, ctx.getScore());
    }

    @Test
    void loseWhenPlayerRunsOutOfLives() throws IOException {
        engineFor(TestMaps.VALID, "player.lives=1\n");
        press(InputAction.CONFIRM);
        engine.getContext().getPlayer().takeDamage();
        engine.tick(0.1);
        assertEquals(GameState.LOSE, engine.getState());
        assertEquals("LOSE", view.last);
    }

    @Test
    void pauseFreezesRealTimerAndRestartBuildsFreshContext() throws IOException {
        engineFor(TestMaps.VALID, "game.timeLimitSec=50\n");
        press(InputAction.CONFIRM);
        GameContext first = engine.getContext();
        engine.tick(2.0);
        press(InputAction.PAUSE);
        int frozen = first.getRemainingTime();
        engine.tick(5.0);
        assertEquals(frozen, first.getRemainingTime());
        press(InputAction.MOVE_DOWN);
        press(InputAction.CONFIRM); // Restart
        assertEquals(GameState.PLAYING, engine.getState());
        assertTrue(engine.getContext() != first);
        assertEquals(50, engine.getContext().getRemainingTime());
        assertEquals(0, engine.getContext().getScore());
    }

    @Test
    void invalidMapShowsErrorInMenuInsteadOfCrashing() throws IOException {
        engineFor("###\n#P#\n###", "");
        press(InputAction.CONFIRM);
        assertEquals(GameState.MENU, engine.getState());
        assertFalse(view.message.isEmpty());
    }

    @Test
    void enemyScoreGoesThroughSessionScoreManager() throws IOException {
        engineFor(TestMaps.VALID, "");
        press(InputAction.CONFIRM);
        GameContext ctx = engine.getContext();
        Enemy victim = ctx.getEnemies().get(0);
        int points = victim.getScoreValue();
        victim.takeDamage(1000);
        engine.tick(0.1); // EnemyManager membersihkan enemy mati dan memanggil addScore
        assertEquals(points, ctx.getScore());
        assertEquals(points, ctx.getScoreManager().getScore());
    }

    /** Membaca grid hasil WorldView seperti yang dilakukan CLIView. */
    private static final class WorldViewProbe {
        private final char[][] grid;

        WorldViewProbe(GameEngine engine) {
            nangorblast.view.WorldView w = engine.getSession().world();
            grid = new char[w.mapHeight()][w.mapWidth()];
            for (int y = 0; y < w.mapHeight(); y++) {
                for (int x = 0; x < w.mapWidth(); x++) {
                    grid[y][x] = w.baseTile(x, y);
                }
            }
            List<nangorblast.view.Renderable> items = new java.util.ArrayList<>(w.renderables());
            items.sort(java.util.Comparator.comparingInt(nangorblast.view.Renderable::getRenderPriority));
            for (nangorblast.view.Renderable r : items) {
                grid[r.getY()][r.getX()] = r.getSymbol();
            }
        }

        char symbolAt(int x, int y) {
            return grid[y][x];
        }

        long countSymbol(char c) {
            long n = 0;
            for (char[] row : grid) {
                for (char v : row) {
                    if (v == c) {
                        n++;
                    }
                }
            }
            return n;
        }
    }
}
