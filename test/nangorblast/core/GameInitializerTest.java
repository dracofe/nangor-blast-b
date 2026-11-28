package nangorblast.core;

import nangorblast.TestMaps;
import nangorblast.common.GameInitializationException;
import nangorblast.common.InvalidMapException;
import nangorblast.common.MapLoadException;
import nangorblast.common.Position;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyFactory;
import nangorblast.enemy.boss.BossEnemy;
import nangorblast.map.MapLoader;
import nangorblast.patterns.EventBus;
import nangorblast.patterns.GameInitializedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameInitializerTest {

    @TempDir
    Path dir;

    private GameInitializer initializerFor(String mapText, String extraProps) throws IOException {
        GameConfig config = GameConfig.load(TestMaps.writeConfig(dir, mapText, extraProps).toString());
        return new GameInitializer(config, new MapLoader(), new EnemyFactory(config, 2, new Random(42)), new EventBus());
    }

    @Test
    void initializePlacesEverythingAtSpawn() throws IOException {
        GameContext ctx = initializerFor(TestMaps.VALID, "player.lives=4\n").initialize();

        assertEquals(new Position(1, 1), ctx.getPlayer().getPosition());
        assertEquals(4, ctx.getPlayer().getLives());
        assertTrue(ctx.getMap().getTile(ctx.getPlayer().getPosition()).hasPlayer());

        assertEquals(GameInitializer.EXPECTED_ENEMY_COUNT, ctx.getEnemies().size());
        long bosses = ctx.getEnemies().stream().filter(e -> e instanceof BossEnemy).count();
        assertEquals(1, bosses);
        for (Enemy e : ctx.getEnemies()) {
            assertTrue(ctx.getMap().getTile(e.getPosition()).hasEnemy(), "tile enemy harus ditandai: " + e.getPosition());
        }

        assertEquals(0, ctx.getScoreManager().getScore());
        assertNotNull(ctx.getEnemyManager());
        assertSame(ctx.getEnemyManager().getBoss(), ctx.getEnemies().get(ctx.getEnemies().size() - 1));
    }

    @Test
    void restartBuildsFreshContext() throws IOException {
        GameInitializer init = initializerFor(TestMaps.VALID, "");
        GameContext first = init.initialize();

        // ubah state sesi pertama seolah game sudah berjalan
        first.getPlayer().takeDamage();
        first.getScoreManager().addScore(first, 100);
        first.getEnemies().get(0).takeDamage(99);

        GameContext second = init.restart();

        assertNotSame(first, second);
        assertNotSame(first.getMap(), second.getMap());
        assertSame(second, init.getCurrent());
        assertEquals(init.getConfig().getPlayerLives(), second.getPlayer().getLives());
        assertEquals(0, second.getScoreManager().getScore());
        assertTrue(second.getEnemies().stream().allMatch(Enemy::isAlive));
    }

    @Test
    void publishesEventWithRestartFlag() throws IOException {
        GameInitializer init = initializerFor(TestMaps.VALID, "");
        List<GameInitializedEvent> received = new ArrayList<>();
        init.getEventBus().subscribe(GameInitializedEvent.class, received::add);

        GameContext first = init.initialize();
        GameContext second = init.restart();

        assertEquals(2, received.size());
        assertFalse(received.get(0).isRestart());
        assertSame(first, received.get(0).getContext());
        assertTrue(received.get(1).isRestart());
        assertSame(second, received.get(1).getContext());
    }

    @Test
    void restartBeforeInitializeActsAsFirstStart() throws IOException {
        GameInitializer init = initializerFor(TestMaps.VALID, "");
        List<GameInitializedEvent> received = new ArrayList<>();
        init.getEventBus().subscribe(GameInitializedEvent.class, received::add);

        init.restart();

        assertFalse(received.get(0).isRestart());
    }

    @Test
    void missingMapFileWrapsMapLoadException() throws IOException {
        GameInitializer init = initializerFor(TestMaps.VALID, "");
        Files.delete(dir.resolve("map.txt"));

        GameInitializationException e = assertThrows(GameInitializationException.class, init::initialize);
        assertInstanceOf(MapLoadException.class, e.getCause());
        assertNull(init.getCurrent());
    }

    @Test
    void invalidMapWrapsInvalidMapException() throws IOException {
        GameInitializer init = initializerFor(TestMaps.FOUR_ENEMIES, "");

        GameInitializationException e = assertThrows(GameInitializationException.class, init::initialize);
        assertInstanceOf(InvalidMapException.class, e.getCause());
    }

    @Test
    void failedRestartKeepsPreviousSession() throws IOException {
        GameInitializer init = initializerFor(TestMaps.VALID, "");
        GameContext first = init.initialize();
        Files.delete(dir.resolve("map.txt"));

        assertThrows(GameInitializationException.class, init::restart);
        assertSame(first, init.getCurrent());
    }

    @Test
    void checkInitialStateReportsBrokenState() throws IOException {
        GameInitializer init = initializerFor(TestMaps.VALID, "");
        GameContext ctx = init.initialize();

        ctx.getPlayer().takeDamage();
        ctx.getEnemies().remove(0);

        List<String> errors = init.checkInitialState(ctx);
        assertTrue(errors.stream().anyMatch(s -> s.contains("nyawa")), errors.toString());
        assertTrue(errors.stream().anyMatch(s -> s.contains("jumlah enemy")), errors.toString());
    }

    @Test
    void shippedDefaultMapInitializes() {
        // config/maps/default-map.txt di repo harus selalu lolos F00
        GameContext ctx = new GameInitializer(GameConfig.load()).initialize();
        assertEquals(GameInitializer.EXPECTED_ENEMY_COUNT, ctx.getEnemies().size());
    }

    @Test
    void rejectsNullDependencies() {
        GameConfig c = new GameConfig();
        assertThrows(IllegalArgumentException.class,
                () -> new GameInitializer(c, null, new EnemyFactory(c), new EventBus()));
    }
}
