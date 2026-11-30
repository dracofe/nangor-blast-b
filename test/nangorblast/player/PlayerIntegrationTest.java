package nangorblast.player;

import nangorblast.TestMaps;
import nangorblast.common.Position;
import nangorblast.core.GameConfig;
import nangorblast.core.GameContext;
import nangorblast.core.GameInitializer;
import nangorblast.engine.ConcurrencyManager;
import nangorblast.engine.GameEngine;
import nangorblast.engine.GameTimer;
import nangorblast.engine.InitializerSessionFactory;
import nangorblast.input.InputAction;
import nangorblast.input.InputHandler;
import nangorblast.map.Tile;
import nangorblast.support.FakeView;
import nangorblast.support.ScriptedKeySource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PlayerIntegrationTest {
    @TempDir
    Path dir;

    private InputHandler input;
    private GameEngine engine;
    private GameContext ctx;
    private Player player;

    @BeforeEach
    void setUp() throws IOException {
        GameConfig config = GameConfig.load(TestMaps.writeConfig(dir, TestMaps.VALID, "").toString());
        input = new InputHandler(new ScriptedKeySource(false));
        engine = new GameEngine(
                new InitializerSessionFactory(new GameInitializer(config), PlayerController::install),
                new FakeView(), input, new GameTimer(config.getTimeLimitSec()), new ConcurrencyManager(), 50);
        press(InputAction.CONFIRM);
        ctx = engine.getContext();
        player = ctx.getPlayer();
    }

    @AfterEach
    void tearDown() {
        engine.shutdown();
    }

    private void press(InputAction action) {
        input.offer(action);
        engine.tick(0.01);
    }

    private void clearEnemies() {
        ctx.getEnemies().forEach(e -> e.setActive(false));
    }

    @Test
    void inputMovesPlayerAndMapOccupancy() {
        clearEnemies();
        press(InputAction.MOVE_DOWN);
        assertEquals(new Position(1, 2), player.getPosition());
        assertFalse(ctx.getMap().getTile(1, 1).hasPlayer());
        assertTrue(ctx.getMap().getTile(1, 2).hasPlayer());
    }

    @Test
    void enemyContactCostsOneLifeUntilInvulnerabilityEnds() {
        ctx.getEnemies().get(0).setPosition(player.getPosition());
        ctx.getEnemyManager().update(ctx, 0);
        ctx.getEnemies().get(0).setPosition(player.getPosition());
        ctx.getEnemyManager().update(ctx, 0);
        assertEquals(2, player.getLives());
    }

    @Test
    void respawnReleasesPendingGate() {
        clearEnemies();
        Tile gate = ctx.getMap().getTile(6, 5);
        ctx.getMap().getEnvironmentManager().toggleGates();
        player.setPosition(gate.getPosition());
        ctx.getMap().onPlayerMove(new Position(1, 1), gate.getPosition());
        ctx.getMap().getEnvironmentManager().toggleGates();
        assertTrue(gate.isWalkable());

        player.takeDamage();

        assertFalse(gate.hasPlayer());
        assertFalse(gate.isWalkable());
        assertTrue(ctx.getMap().getTile(1, 1).hasPlayer());
    }

    @Test
    void enemyAndBombTilesBlockPlayer() {
        ctx.getEnemies().get(0).setPosition(new Position(2, 1));
        assertEquals(MoveResult.BLOCKED, player.move(nangorblast.common.Direction.RIGHT));
        ctx.getMap().setBombOccupied(new Position(1, 2), true);
        assertEquals(MoveResult.BLOCKED, player.move(nangorblast.common.Direction.DOWN));
    }

    @Test
    void invulnerabilityFreezesWhilePaused() {
        clearEnemies();
        player.takeDamage();
        press(InputAction.PAUSE);
        engine.tick(5.0);
        assertTrue(player.isInvulnerable());
        press(InputAction.CONFIRM);
        engine.tick(2.0);
        assertFalse(player.isInvulnerable());
    }

    @Test
    void restartCreatesFreshControllablePlayer() {
        player.takeDamage();
        press(InputAction.PAUSE);
        press(InputAction.MOVE_DOWN);
        press(InputAction.CONFIRM);
        Player fresh = engine.getContext().getPlayer();
        assertNotSame(player, fresh);
        assertEquals(3, fresh.getLives());
        assertFalse(fresh.isInvulnerable());
        press(InputAction.MOVE_DOWN);
        assertEquals(new Position(1, 2), fresh.getPosition());
    }
}
