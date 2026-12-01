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

    @Test
    void keysSelectAndPlaceBombAndHudShowsIt() {
        clearEnemies();
        press(InputAction.SELECT_PUMPED);
        press(InputAction.PLACE_BOMB);
        assertEquals(nangorblast.bomb.BombType.PUMPED, ctx.getBombs().get(0).getType());
        assertEquals("Bomb: Pumped 1/1", engine.getSession().world().hudExtras().get(0));
        assertTrue(engine.getSession().world().renderables().stream().anyMatch(r -> r.getSymbol() == 'O'));
        player.unlockRemote();
        press(InputAction.SELECT_REMOTE);
        assertEquals("Bomb: Remote 1/1", engine.getSession().world().hudExtras().get(0));
    }

    @Test
    void fuseAndExplosionFreezeWhilePaused() {
        clearEnemies();
        press(InputAction.PLACE_BOMB);
        double fuse = ctx.getBombs().get(0).getFuseTime();
        press(InputAction.PAUSE);
        engine.tick(10);
        assertEquals(fuse, ctx.getBombs().get(0).getFuseTime());
    }

    @Test
    void remoteDetonatesFromKey() {
        clearEnemies();
        player.unlockRemote();
        press(InputAction.SELECT_REMOTE);
        press(InputAction.PLACE_BOMB);
        press(InputAction.DETONATE);
        assertTrue(ctx.getBombs().isEmpty());
        assertEquals(2, player.getLives());
    }

    @Test
    void restartResetsSelectionAndBombs() {
        clearEnemies();
        press(InputAction.SELECT_PUMPED);
        press(InputAction.PLACE_BOMB);
        press(InputAction.PAUSE);
        press(InputAction.MOVE_DOWN);
        press(InputAction.CONFIRM);
        GameContext fresh = engine.getContext();
        assertEquals(nangorblast.bomb.BombType.NORMAL, fresh.getPlayer().getSelectedBomb());
        assertTrue(fresh.getBombs().isEmpty());
    }

    @Test
    void remoteAndPumpedKeysAreMapped() {
        assertEquals(InputAction.SELECT_REMOTE, input.translate('3'));
        assertEquals(InputAction.SELECT_PUMPED, input.translate('E'));
    }

    @Test
    void installRegistersEnemiesAsExplosionListeners() {
        nangorblast.enemy.Enemy enemy = ctx.getEnemies().get(0);
        player.setPosition(enemy.getPosition().move(1, 0));
        player.unlockRemote();
        player.selectBomb(nangorblast.bomb.BombType.REMOTE);
        nangorblast.engine.PlayerActionHandler actions = engine.getSession().playerActions();
        actions.handle(ctx, java.util.List.of(InputAction.PLACE_BOMB, InputAction.DETONATE));
        assertFalse(enemy.isAlive());
    }

    @Test
    void walkingOntoPowerUpCollectsIt() {
        clearEnemies();
        Tile tile = ctx.getMap().getTile(1, 2);
        tile.setPowerUp(new nangorblast.powerup.PowerUp(tile.getPosition(), nangorblast.powerup.PowerUpType.FIRE_UP));
        engine.getSession().playerActions().handle(ctx, java.util.List.of(InputAction.MOVE_DOWN));
        assertEquals(2, player.getBlastRange());
        assertFalse(tile.hasPowerUp());
    }

    @Test
    void instantModeExplodesOnNumberKeyWithoutHurtingOwner() {
        clearEnemies();
        ctx.getConfig().setInstantBomb(true);
        engine.getSession().playerActions().handle(ctx, java.util.List.of(InputAction.SELECT_PUMPED));
        assertTrue(ctx.getBombs().isEmpty());
        assertEquals(nangorblast.bomb.BombType.PUMPED, ctx.getExplosions().get(0).getBombType());
        assertEquals(3, player.getLives());
        engine.tick(0.2);
        assertEquals(3, player.getLives());
    }

    @Test
    void instantModeStillNeedsDetonatorForRemote() {
        clearEnemies();
        ctx.getConfig().setInstantBomb(true);
        engine.getSession().playerActions().handle(ctx, java.util.List.of(InputAction.SELECT_REMOTE));
        assertTrue(ctx.getExplosions().isEmpty());
    }

    @Test
    void instantModeKillsEnemies() {
        ctx.getConfig().setInstantBomb(true);
        nangorblast.enemy.Enemy enemy = ctx.getEnemies().get(0);
        player.setPosition(enemy.getPosition().move(1, 0));
        engine.getSession().playerActions().handle(ctx, java.util.List.of(InputAction.SELECT_NORMAL));
        assertFalse(enemy.isAlive());
    }

    @Test
    void numberKeyOnlySelectsInNormalMode() {
        clearEnemies();
        engine.getSession().playerActions().handle(ctx, java.util.List.of(InputAction.SELECT_NORMAL));
        assertTrue(ctx.getBombs().isEmpty());
        assertTrue(ctx.getExplosions().isEmpty());
        assertFalse(GameConfig.load().isInstantBomb());
    }
}
