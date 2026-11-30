package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.enemy.EnemyFactory;
import nangorblast.enemy.EnemyManager;
import nangorblast.enemy.NormalEnemy;
import nangorblast.enemy.boss.Leviathan;
import nangorblast.core.GameConfig;
import nangorblast.map.GameMap;
import nangorblast.map.GateState;
import nangorblast.map.Tile;
import nangorblast.map.TileType;
import nangorblast.map.block.Block;
import nangorblast.map.block.DestructibleBlock;
import nangorblast.map.block.IndestructibleBlock;
import nangorblast.map.block.ReinforcedBlock;
import nangorblast.player.ContextGameWorld;
import nangorblast.player.MoveResult;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpType;
import nangorblast.common.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BombManagerTest {
    private final Position center = new Position(5, 5);
    private GameMap map;
    private Player player;
    private GameContext ctx;
    private BombManager bombs;

    @BeforeEach
    void setUp() {
        start(1, 1);
    }

    private void start(int capacity, int range) {
        map = new GameMap();
        map.setPlayerSpawn(new Position(0, 0));
        player = new Player(new Position(0, 0), 3, capacity, range);
        ctx = new GameContext(map, player);
        player.setWorld(new ContextGameWorld(ctx));
        bombs = new BombManager(ctx);
        player.setPosition(center);
    }

    private void placeAt(int x, int y) {
        player.setPosition(new Position(x, y));
        assertTrue(bombs.placeBomb());
    }

    private void flee() {
        player.setPosition(new Position(13, 9));
    }

    private void put(Block block, TileType type) {
        Tile tile = new Tile(block.getPosition(), type);
        tile.setBlock(block);
        map.setTile(block.getPosition(), tile);
    }

    private Explosion blast() {
        assertEquals(1, ctx.getExplosions().size());
        return ctx.getExplosions().get(0);
    }

    @Test
    void normalBombExplodesAfterThreeSeconds() {
        assertTrue(bombs.placeBomb());
        assertTrue(map.getTile(center).hasBomb());
        flee();
        bombs.update(ctx, 2.9);
        assertTrue(ctx.getExplosions().isEmpty());
        bombs.update(ctx, 0.1);
        assertEquals(5, blast().getAffectedTiles().size());
        assertFalse(map.getTile(center).hasBomb());
        assertTrue(ctx.getBombs().isEmpty());
    }

    @Test
    void pumpedBombIsSlowerAndTwoTilesLonger() {
        player.selectBomb(BombType.PUMPED);
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 4.4);
        assertTrue(ctx.getExplosions().isEmpty());
        bombs.update(ctx, 0.1);
        assertEquals(3, blast().getBlastRange());
    }

    @Test
    void pumpedRangeStopsAtSeven() {
        start(1, 5);
        player.selectBomb(BombType.PUMPED);
        bombs.placeBomb();
        assertEquals(7, ctx.getBombs().get(0).getBlastRange());
    }

    @Test
    void remoteNeedsDetonatorAndManualTrigger() {
        assertFalse(player.selectBomb(BombType.REMOTE));
        assertEquals(BombType.NORMAL, player.getSelectedBomb());
        player.unlockRemote();
        assertTrue(player.selectBomb(BombType.REMOTE));
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 60);
        assertTrue(ctx.getExplosions().isEmpty());
        assertTrue(bombs.detonateRemote());
        assertEquals(BombType.REMOTE, blast().getBombType());
        assertFalse(bombs.detonateRemote());
    }

    @Test
    void detonateTriggersAllRemotesButNotTimedBombs() {
        start(3, 1);
        player.unlockRemote();
        player.selectBomb(BombType.REMOTE);
        placeAt(1, 1);
        placeAt(1, 8);
        player.selectBomb(BombType.NORMAL);
        placeAt(8, 5);
        flee();
        bombs.detonateRemote();
        assertEquals(2, ctx.getExplosions().size());
        assertEquals(1, ctx.getBombs().size());
    }

    @Test
    void selectionDoesNotChangePlacedBomb() {
        bombs.placeBomb();
        player.selectBomb(BombType.PUMPED);
        assertEquals(BombType.NORMAL, ctx.getBombs().get(0).getType());
    }

    @Test
    void capacityReturnsWhenExplosionEnds() {
        bombs.placeBomb();
        flee();
        assertFalse(bombs.placeBomb());
        bombs.update(ctx, 3);
        assertFalse(bombs.placeBomb());
        bombs.update(ctx, 0.5);
        assertTrue(ctx.getExplosions().isEmpty());
        assertTrue(bombs.placeBomb());
    }

    @Test
    void twoBombsCannotShareTile() {
        start(2, 1);
        assertTrue(bombs.placeBomb());
        assertFalse(bombs.placeBomb());
        assertEquals(1, player.getActiveBombs());
    }

    @Test
    void playerCanLeaveButNotReenterBombTile() {
        bombs.placeBomb();
        assertEquals(MoveResult.MOVED, player.move(Direction.RIGHT));
        player.update(1);
        assertEquals(MoveResult.BLOCKED, player.move(Direction.LEFT));
    }

    @Test
    void indestructibleBlockStopsBlast() {
        start(1, 3);
        put(new IndestructibleBlock(new Position(6, 5)), TileType.INDESTRUCTIBLE_BLOCK);
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 3);
        assertFalse(blast().getAffectedTiles().contains(new Position(6, 5)));
        assertFalse(blast().getAffectedTiles().contains(new Position(7, 5)));
        assertFalse(map.isWalkable(new Position(6, 5)));
    }

    @Test
    void destructibleBlockBreaksDropsPowerUpAndStopsBlast() {
        start(1, 3);
        Position at = new Position(6, 5);
        put(new DestructibleBlock(at, new PowerUp(at, PowerUpType.HEART)), TileType.DESTRUCTIBLE_BLOCK);
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 3);
        assertTrue(map.isWalkable(at));
        assertEquals('h', map.getTile(at).getSymbol());
        assertFalse(blast().getAffectedTiles().contains(at));
        assertFalse(blast().getAffectedTiles().contains(new Position(7, 5)));
        bombs.update(ctx, 0.4);
        assertTrue(map.getTile(at).hasPowerUp());
    }

    @Test
    void chainedBombsDoNotShootThroughSameBlock() {
        start(2, 3);
        Position at = new Position(7, 5);
        put(new DestructibleBlock(at, null, 0, null), TileType.DESTRUCTIBLE_BLOCK);
        placeAt(5, 5);
        placeAt(6, 5);
        flee();
        bombs.update(ctx, 3);
        assertTrue(map.isWalkable(at));
        assertEquals('.', map.getTile(at).getSymbol());
        for (Explosion explosion : ctx.getExplosions()) {
            assertFalse(explosion.getAffectedTiles().contains(new Position(8, 5)));
        }
    }

    @Test
    void reinforcedBlockOnlyBreaksToPumped() {
        Position at = new Position(6, 5);
        put(new ReinforcedBlock(at), TileType.REINFORCED_BLOCK);
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 3);
        assertFalse(map.isWalkable(at));
        bombs.update(ctx, 0.5);
        player.setPosition(center);
        player.selectBomb(BombType.PUMPED);
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 4.5);
        assertTrue(map.isWalkable(at));
    }

    @Test
    void closedGateStopsBlastAndOpenGateDoesNot() {
        Tile gate = new Tile(new Position(6, 5), TileType.GATE_CLOSED);
        map.setTile(gate.getPosition(), gate);
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 3);
        assertFalse(blast().getAffectedTiles().contains(gate.getPosition()));
        bombs.update(ctx, 0.5);
        map.getEnvironmentManager().setGlobalGateState(GateState.OPEN);
        player.setPosition(center);
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 3);
        assertTrue(blast().getAffectedTiles().contains(gate.getPosition()));
    }

    @Test
    void chainReactionReachesEveryBombOnce() {
        start(3, 2);
        player.selectBomb(BombType.PUMPED);
        placeAt(5, 5);
        placeAt(7, 5);
        player.selectBomb(BombType.NORMAL);
        placeAt(3, 5);
        flee();
        bombs.update(ctx, 3);
        assertEquals(3, ctx.getExplosions().size());
        assertTrue(ctx.getBombs().isEmpty());
        bombs.update(ctx, 0.5);
        assertEquals(0, player.getActiveBombs());
    }

    @Test
    void explosionHurtsOwnerOnce() {
        bombs.placeBomb();
        bombs.update(ctx, 3);
        assertEquals(2, player.getLives());
        player.setPosition(center);
        bombs.update(ctx, 0.1);
        assertEquals(2, player.getLives());
    }

    @Test
    void walkingIntoActiveExplosionHurts() {
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 3);
        player.setPosition(center);
        bombs.update(ctx, 0.1);
        assertEquals(2, player.getLives());
    }

    @Test
    void explosionKillsEnemyAndScores() {
        EnemyManager enemies = new EnemyManager(ctx, ctx.getLock(), ctx.getScoreManager());
        bombs.addListener(enemies);
        NormalEnemy enemy = new EnemyFactory(GameConfig.defaults()).createPatrolEnemy(new Position(6, 5), map);
        enemies.addEnemy(enemy);
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 3);
        assertFalse(enemy.isAlive());
        assertEquals(100, ctx.getScore());
        assertFalse(map.getTile(6, 5).hasEnemy());
    }

    @Test
    void bossIgnoresExplosionUnlessVulnerable() {
        Leviathan boss = new Leviathan(new Position(6, 5));
        EnemyManager enemies = new EnemyManager(ctx, ctx.getLock(), ctx.getScoreManager());
        bombs.addListener(enemies);
        enemies.addEnemy(boss);
        bombs.placeBomb();
        flee();
        bombs.update(ctx, 3);
        assertEquals(Leviathan.MAX_HEALTH, boss.getHealth());
    }

    @Test
    void existingExplosionTriggersLaterBomb() {
        start(2, 1);
        placeAt(5, 5);
        flee();
        bombs.update(ctx, 3);
        player.unlockRemote();
        player.selectBomb(BombType.REMOTE);
        placeAt(5, 6);
        flee();
        bombs.update(ctx, 0.1);
        assertEquals(List.of(BombType.NORMAL, BombType.REMOTE),
                ctx.getExplosions().stream().map(Explosion::getBombType).toList());
    }
}
