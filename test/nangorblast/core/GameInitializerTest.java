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
import nangorblast.map.block.DestructibleBlock;
import nangorblast.patterns.EventBus;
import nangorblast.patterns.GameInitializedEvent;
import nangorblast.powerup.PowerUp;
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
        GameInitializer init = initializerFor(TestMaps.VALID, "player.lives=4\ngame.timeLimitSec=90\n");
        GameContext ctx = init.initialize();

        assertEquals(new Position(1, 1), ctx.getPlayer().getPosition());
        assertEquals(4, ctx.getPlayer().getLives());
        assertTrue(ctx.getMap().getTile(ctx.getPlayer().getPosition()).hasPlayer());

        assertEquals(GameInitializer.EXPECTED_ENEMY_COUNT, ctx.getEnemies().size());
        long bosses = ctx.getEnemies().stream().filter(e -> e instanceof BossEnemy).count();
        assertEquals(1, bosses);
        for (Enemy e : ctx.getEnemies()) {
            assertTrue(ctx.getMap().getTile(e.getPosition()).hasEnemy(), "tile enemy harus ditandai: " + e.getPosition());
        }

        assertEquals(0, ctx.getScore());
        assertEquals(init.getConfig().getTimeLimitSec(), ctx.getRemainingTime());
        assertNotNull(ctx.getEnemyManager());
        assertSame(ctx.getEnemyManager().getBoss(), ctx.getEnemies().get(ctx.getEnemies().size() - 1));
    }

    @Test
    void restartBuildsFreshContext() throws IOException {
        GameInitializer init = initializerFor(TestMaps.VALID, "");
        GameContext first = init.initialize();

        first.getPlayer().takeDamage();
        first.setScore(100);
        first.setRemainingTime(10);
        first.getEnemies().get(0).takeDamage(99);

        GameContext second = init.restart();

        assertNotSame(first, second);
        assertNotSame(first.getMap(), second.getMap());
        assertSame(second, init.getCurrent());
        assertEquals(init.getConfig().getPlayerLives(), second.getPlayer().getLives());
        assertEquals(0, second.getScore());
        assertEquals(init.getConfig().getTimeLimitSec(), second.getRemainingTime());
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
        ctx.setScore(5);

        List<String> errors = init.checkInitialState(ctx);
        assertTrue(errors.stream().anyMatch(s -> s.contains("nyawa")), errors.toString());
        assertTrue(errors.stream().anyMatch(s -> s.contains("jumlah enemy")), errors.toString());
        assertTrue(errors.stream().anyMatch(s -> s.contains("skor awal")), errors.toString());
    }

    @Test
    void shippedDefaultMapInitializes() {
        GameContext ctx = new GameInitializer(GameConfig.load()).initialize();
        assertEquals(GameInitializer.EXPECTED_ENEMY_COUNT, ctx.getEnemies().size());
    }

    @Test
    void rejectsNullDependencies() {
        GameConfig c = new GameConfig();
        assertThrows(IllegalArgumentException.class,
                () -> new GameInitializer(c, null, new EnemyFactory(c), new EventBus()));
    }

    @Test
    void shippedMapMatchesBlueResortSpec() throws IOException {
        assertEquals(List.of(
                "##############",
                "#P...W...D..X#",
                "#.##W##.##.E.#",
                "#..SWG...D...#",
                "###WWW##.##..#",
                "#.E.W...#....#",
                "#D..G...W..B.#",
                "#...S.E.W....#",
                "#E......D...E#",
                "##############"),
                Files.readAllLines(Path.of(GameConfig.load().getMapPath())));
    }

    @Test
    void bombConfigReachesPlayer() throws IOException {
        GameContext ctx = initializerFor(TestMaps.VALID, "player.maxBombs=2\nplayer.bombRange=4\n").initialize();
        assertEquals(2, ctx.getPlayer().getBombCapacity());
        assertEquals(4, ctx.getPlayer().getBlastRange());
    }

    @Test
    void configAboveMaximumIsCapped() throws IOException {
        GameContext ctx = initializerFor(TestMaps.VALID,
                "player.lives=99\nplayer.maxBombs=99\nplayer.bombRange=99\n").initialize();
        assertEquals(5, ctx.getPlayer().getLives());
        assertEquals(3, ctx.getPlayer().getBombCapacity());
        assertEquals(5, ctx.getPlayer().getBlastRange());
    }

    @Test
    void contextExposesBlocksAndPowerUps() throws IOException {
        GameContext ctx = initializerFor(TestMaps.VALID, "").initialize();
        int before = ctx.getBlocks().size();
        assertTrue(before > 0);
        assertTrue(ctx.getPowerUps().isEmpty());
        DestructibleBlock block = (DestructibleBlock) ctx.getBlocks().stream()
                .filter(b -> b instanceof DestructibleBlock).findFirst().orElseThrow();
        PowerUp drop = block.destroyAndDropPowerUp();
        ctx.getMap().getTile(block.getPosition()).setPowerUp(drop);
        assertEquals(before - 1, ctx.getBlocks().size());
        assertEquals(List.of(drop), ctx.getPowerUps());
    }

    @Test
    void sessionLoggerReceivesEvents() throws IOException {
        GameInitializer init = initializerFor(TestMaps.VALID, "");
        SessionLogger logger = SessionLogger.attach(init.getEventBus());
        init.initialize();
        init.restart();
        assertEquals(2, logger.getSessionCount());
    }
}
