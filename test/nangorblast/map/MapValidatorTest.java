package nangorblast.map;

import nangorblast.common.Position;
import nangorblast.powerup.PowerUpType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapValidatorTest {
    private final MapValidator validator = new MapValidator();

    private MapMaker createValidMakerWithExposedRemote() {
        MapMaker maker = new MapMaker();
        maker.setPlayerSpawn(1, 1);
        maker.placeExposedPowerUp(2, 1, PowerUpType.REMOTE_DETONATOR);
        maker.addNormalEnemySpawn(4, 1);
        maker.addNormalEnemySpawn(6, 1);
        maker.addNormalEnemySpawn(8, 1);
        maker.addNormalEnemySpawn(10, 1);
        maker.addNormalEnemySpawn(12, 1);
        maker.setBossSpawn(11, 8);
        maker.setExit(12, 8);
        return maker;
    }

    @Test
    void validMapWithExposedRemoteDetonatorPasses() {
        MapMaker maker = createValidMakerWithExposedRemote();
        MapValidator.ValidationResult result = validator.validate(maker.getGameMap());
        assertTrue(result.isValid(), result.toString());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void validMapWithHiddenRemoteDetonatorInDestructibleBlockPasses() {
        MapMaker maker = createValidMakerWithExposedRemote();
        maker.clearTile(2, 1);
        maker.placeDestructibleBlock(2, 1, PowerUpType.REMOTE_DETONATOR);
        MapValidator.ValidationResult result = validator.validate(maker.getGameMap());
        assertTrue(result.isValid(), result.toString());
    }

    @Test
    void nullAndWrongDimensionsFailValidation() {
        assertFalse(validator.validate(null).isValid());

        GameMap small = new GameMap(13, 10);
        MapValidator.ValidationResult resSmall = validator.validate(small);
        assertFalse(resSmall.isValid());
        assertTrue(resSmall.getErrors().stream().anyMatch(e -> e.contains("dimensions")));

        GameMap shortMap = new GameMap(14, 9);
        assertFalse(validator.validate(shortMap).isValid());
    }

    @Test
    void missingOrWrongEntityCountsFailValidation() {
        MapMaker maker = createValidMakerWithExposedRemote();
        maker.clearTile(1, 1); // remove P
        maker.removeNormalEnemySpawn(4, 1); // 4 E
        maker.clearTile(11, 8); // remove B
        maker.clearTile(12, 8); // remove X

        MapValidator.ValidationResult res = validator.validate(maker.getGameMap());
        assertFalse(res.isValid());
        String joined = String.join(" | ", res.getErrors());
        assertTrue(joined.contains("Player"), joined);
        assertTrue(joined.contains("5 Normal Enemy"), joined);
        assertTrue(joined.contains("Boss"), joined);
        assertTrue(joined.contains("Exit"), joined);
    }

    @Test
    void nonWalkableSpawnsFailValidation() {
        MapMaker maker = createValidMakerWithExposedRemote();
        GameMap map = maker.getGameMap();

        // Force P onto a Destructible Block
        map.setTile(1, 1, new Tile(new Position(1, 1), TileType.DESTRUCTIBLE_BLOCK));
        map.getTile(1, 1).setBlock(new nangorblast.map.block.DestructibleBlock(new Position(1, 1)));
        // Force E onto a Reinforced Block
        map.setTile(4, 1, new Tile(new Position(4, 1), TileType.REINFORCED_BLOCK));
        map.getTile(4, 1).setBlock(new nangorblast.map.block.ReinforcedBlock(new Position(4, 1)));
        // Force B onto a closed Gate
        map.setTile(11, 8, new Tile(new Position(11, 8), TileType.GATE_CLOSED));

        MapValidator.ValidationResult res = validator.validate(map);
        assertFalse(res.isValid());
        String joined = String.join(" | ", res.getErrors());
        assertTrue(joined.contains("Player spawn must be placed on a walkable tile"), joined);
        assertTrue(joined.contains("Enemy spawn must be placed on a walkable tile"), joined);
        assertTrue(joined.contains("Boss spawn must be placed on a walkable tile"), joined);
    }

    @Test
    void overlappingSpawnsFailValidation() {
        MapMaker maker = createValidMakerWithExposedRemote();
        GameMap map = maker.getGameMap();
        map.setBossSpawn(new Position(1, 1)); // overlap P and B

        MapValidator.ValidationResult res = validator.validate(map);
        assertFalse(res.isValid());
        assertTrue(res.getErrors().stream().anyMatch(e -> e.contains("overlaps")));
    }

    @Test
    void missingRemoteDetonatorFailsValidation() {
        MapMaker maker = createValidMakerWithExposedRemote();
        maker.clearTile(2, 1);
        maker.placeDestructibleBlock(2, 1); // D without hidden r

        MapValidator.ValidationResult res = validator.validate(maker.getGameMap());
        assertFalse(res.isValid());
        assertTrue(res.getErrors().stream().anyMatch(e -> e.contains("Remote Detonator")), res.toString());
    }

    @Test
    void unreachableRemoteDetonatorFailsValidation() {
        MapMaker maker = createValidMakerWithExposedRemote();
        maker.clearTile(2, 1);
        // Box off (12, 2) completely with indestructible blocks and put r inside
        maker.placeIndestructibleBlock(12, 1);
        maker.addNormalEnemySpawn(2, 2); // keep 5 E spawns
        maker.placeIndestructibleBlock(11, 2);
        maker.placeIndestructibleBlock(11, 3);
        maker.placeIndestructibleBlock(12, 3);
        maker.placeExposedPowerUp(12, 2, PowerUpType.REMOTE_DETONATOR);

        MapValidator.ValidationResult res = validator.validate(maker.getGameMap());
        assertFalse(res.isValid());
        assertTrue(res.getErrors().stream().anyMatch(e -> e.contains("Remote Detonator")), res.toString());
    }

    @Test
    void unreachableBossExitOrEnemyFailsValidation() {
        MapMaker maker = createValidMakerWithExposedRemote();
        // Wall off bottom-right corner containing B=(11,8) and X=(12,8)
        maker.placeIndestructibleBlock(10, 8);
        maker.placeIndestructibleBlock(10, 7);
        maker.placeIndestructibleBlock(11, 7);
        maker.placeIndestructibleBlock(12, 7);

        MapValidator.ValidationResult res = validator.validate(maker.getGameMap());
        assertFalse(res.isValid());
        String joined = String.join(" | ", res.getErrors());
        assertTrue(joined.contains("Boss"), joined);
        assertTrue(joined.contains("Exit"), joined);
    }

    @Test
    void closedGateWithReachableSwitchIsSolvable() {
        MapMaker maker = createValidMakerWithExposedRemote();
        // Separate column 10..12 with # and a closed Gate G at (10,8)
        for (int y = 1; y <= 7; y++) {
            maker.placeIndestructibleBlock(10, y);
        }
        maker.clearTile(10, 1); // remove enemy from (10,1)
        maker.addNormalEnemySpawn(3, 3);
        maker.placeGate(10, 8, GateState.CLOSED);
        maker.placeSwitch(5, 5);

        MapValidator.ValidationResult res = validator.validate(maker.getGameMap());
        assertTrue(res.isValid(), res.toString());
    }

    @Test
    void closedGateWithoutSwitchFailsValidation() {
        MapMaker maker = createValidMakerWithExposedRemote();
        maker.clearTile(10, 1);
        maker.addNormalEnemySpawn(3, 3);
        for (int y = 1; y <= 7; y++) {
            maker.placeIndestructibleBlock(10, y);
        }
        maker.placeGate(10, 8, GateState.CLOSED);

        MapValidator.ValidationResult res = validator.validate(maker.getGameMap());
        assertFalse(res.isValid());
        assertTrue(res.getErrors().stream().anyMatch(e -> e.contains("Boss") || e.contains("Exit")), res.toString());
    }

@Test
    void snakeOfReinforcedBlocksExceeding300SecondsFailsValidation() {
        MapMaker maker = new MapMaker();
        // Fill y=1..8, x=1..12 with R blocks, then carve a long winding snake of R tiles
        for (int y = 1; y <= 8; y++) {
            for (int x = 1; x <= 12; x++) {
                maker.placeReinforcedBlock(x, y);
            }
        }

        // Block off interior shortcuts with '#' so the only path from P=(1,1) goes down col 1,
        // across y=8 to col 12, up col 12 to y=1, and down col 11 to r=(11,8), B=(10,8), X=(9,8)
        for (int y = 1; y <= 7; y++) {
            for (int x = 2; x <= 11; x++) {
                maker.placeIndestructibleBlock(x, y);
            }
        }

        // Place 5 E spawns on walkable tiles connected near the start/corridor
        maker.clearTile(2, 1);
        maker.clearTile(2, 2);
        maker.clearTile(2, 3);
        maker.clearTile(2, 4);
        maker.clearTile(2, 5);
        // Open a doorway from (1,1) -> (2,1) so the 5 E spawns are reachable
        maker.setPlayerSpawn(1, 1);
        maker.addNormalEnemySpawn(2, 1);
        maker.addNormalEnemySpawn(2, 2);
        maker.addNormalEnemySpawn(2, 3);
        maker.addNormalEnemySpawn(2, 4);
        maker.addNormalEnemySpawn(2, 5);

        // Along y=8 (x=1..12), up x=12 (y=8..1), across y=1 (x=12..11), down x=11 (y=1..8):
        // That alone is 12 + 7 + 1 + 7 = 27 R tiles on the main perimeter, plus more if we weave.
        // To exceed 300s (>280s of block clearing), let's weave across all 8 rows:
        // Reset grid and build a 60+ R-block serpentine path
        maker = new MapMaker();
        for (int y = 1; y <= 8; y++) {
            for (int x = 1; x <= 12; x++) {
                maker.placeReinforcedBlock(x, y);
            }
        }
        // Keep columns 1..10 as R blocks, separate with '#' dividers every other row
        for (int x = 1; x <= 9; x++) {
            maker.placeIndestructibleBlock(x, 2);
            maker.placeIndestructibleBlock(x, 4);
            maker.placeIndestructibleBlock(x, 6);
        }
        // Serpentine path:
        // y=1: x=1..10 (10 R) -> down x=10 y=2 (1 R) -> left y=2 x=10 (already R)
        // Let's keep it simple and exact:
        // y=1 (x=1..10: 10), y=2 (x=10: 1), y=3 (x=10..1: 10), y=4 (x=1: 1),
        // y=5 (x=1..10: 10), y=6 (x=10: 1), y=7 (x=10..1: 10), y=8 (x=1..10: 10)
        // Total along this snake = 10 + 1 + 10 + 1 + 10 + 1 + 10 + 10 = 53 R tiles!
        for (int x = 1; x <= 9; x++) maker.placeIndestructibleBlock(x, 2);
        for (int x = 2; x <= 10; x++) maker.placeIndestructibleBlock(x, 4);
        for (int x = 1; x <= 9; x++) maker.placeIndestructibleBlock(x, 6);
        for (int x = 2; x <= 10; x++) maker.placeIndestructibleBlock(x, 7);

        maker.setPlayerSpawn(1, 1);
        maker.addNormalEnemySpawn(2, 1);
        maker.addNormalEnemySpawn(3, 1);
        maker.addNormalEnemySpawn(4, 1);
        maker.addNormalEnemySpawn(5, 1);
        maker.addNormalEnemySpawn(6, 1);

        maker.placeExposedPowerUp(10, 8, PowerUpType.REMOTE_DETONATOR);
        maker.setBossSpawn(9, 8);
        maker.setExit(8, 8);

        MapValidator.ValidationResult res = validator.validate(maker.getGameMap());
        assertFalse(res.isValid());
        assertTrue(res.getErrors().stream().anyMatch(e -> e.contains("300 seconds")), res.toString());
    }
}
