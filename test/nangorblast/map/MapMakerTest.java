package nangorblast.map;

import nangorblast.common.InvalidMapException;
import nangorblast.common.Position;
import nangorblast.map.block.DestructibleBlock;
import nangorblast.powerup.PowerUpType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MapMakerTest {

    @TempDir
    Path tempDir;

    private MapMaker buildValidMaker() {
        MapMaker maker = new MapMaker();
        maker.setPlayerSpawn(1, 1);
        maker.placeDestructibleBlock(2, 1, PowerUpType.REMOTE_DETONATOR);
        maker.placeReinforcedBlock(3, 1);
        maker.placeWaterTile(4, 2);
        maker.placeSwitch(5, 2);
        maker.placeGate(6, 2, GateState.CLOSED);
        maker.placeLavaTile(4, 3);
        maker.placeIceTile(5, 3);
        maker.placeLaserTile(6, 3);
        maker.placeExposedPowerUp(2, 2, PowerUpType.FIRE_UP);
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
    void creates14x10GridWithIndestructibleBorders() {
        MapMaker maker = new MapMaker();
        GameMap map = maker.getGameMap();
        assertEquals(14, map.getWidth());
        assertEquals(10, map.getHeight());
        assertEquals(TileType.INDESTRUCTIBLE_BLOCK, map.getTile(0, 0).getType());
        assertEquals(TileType.INDESTRUCTIBLE_BLOCK, map.getTile(13, 9).getType());
        assertEquals(TileType.WALKABLE, map.getTile(1, 1).getType());
    }

    @Test
    void placesAndClearsAllTilesEntitiesAndHiddenPowerUps() {
        MapMaker maker = new MapMaker();
        maker.placeLavaTile(3, 3);
        assertEquals(TileType.LAVA, maker.getGameMap().getTile(3, 3).getType());
        maker.placeIceTile(3, 4);
        assertEquals(TileType.ICE, maker.getGameMap().getTile(3, 4).getType());
        maker.placeLaserTile(3, 5);
        assertEquals(TileType.LASER, maker.getGameMap().getTile(3, 5).getType());

        maker.placeDestructibleBlock(4, 4);
        maker.placePowerUp(4, 4, PowerUpType.SPEED_UP);
        assertEquals(PowerUpType.SPEED_UP, maker.getHiddenPowerUp(4, 4));

        maker.placePowerUp(4, 5, PowerUpType.HEART);
        assertTrue(maker.getGameMap().getTile(4, 5).hasPowerUp());
        assertEquals(PowerUpType.HEART, maker.getGameMap().getTile(4, 5).getPowerUp().getType());

        // Moving exit clears old exit tile
        maker.setExit(8, 8);
        assertEquals(TileType.EXIT, maker.getGameMap().getTile(8, 8).getType());
        maker.setExit(9, 8);
        assertEquals(TileType.WALKABLE, maker.getGameMap().getTile(8, 8).getType());
        assertEquals(TileType.EXIT, maker.getGameMap().getTile(9, 8).getType());

        // Overwriting switch/gate removes stale entries from EnvironmentManager
        maker.placeSwitch(2, 5);
        maker.placeGate(2, 6, GateState.CLOSED);
        assertEquals(1, maker.getGameMap().getEnvironmentManager().getSwitchPositions().size());
        assertEquals(1, maker.getGameMap().getEnvironmentManager().getGateTiles().size());
        maker.clearTile(2, 5);
        maker.clearTile(2, 6);
        assertTrue(maker.getGameMap().getEnvironmentManager().getSwitchPositions().isEmpty());
        assertTrue(maker.getGameMap().getEnvironmentManager().getGateTiles().isEmpty());
    }

    @Test
    void blocksSavingInvalidMap() {
        MapMaker maker = new MapMaker();
        Path target = tempDir.resolve("bad-map.txt");

        InvalidMapException ex = assertThrows(InvalidMapException.class, () -> maker.saveToFile(target));
        assertFalse(ex.getValidationErrors().isEmpty());
        assertFalse(Files.exists(target));
    }

    @Test
    void savesAndReloadsValidCustomMapWithHiddenAndExposedPowerUps() throws Exception {
        MapMaker maker = buildValidMaker();
        MapRepository repo = new MapRepository(tempDir);

        Path saved = repo.saveValidated(maker, "my-custom_map");
        assertTrue(Files.exists(saved));
        assertEquals("my-custom_map.txt", saved.getFileName().toString());

        GameMap reloaded = repo.loadForPlay(saved);
        assertEquals(new Position(1, 1), reloaded.getPlayerSpawn());
        assertEquals(5, reloaded.getNormalEnemySpawns().size());
        assertEquals(new Position(11, 8), reloaded.getBossSpawn());
        assertEquals(new Position(12, 8), reloaded.getExitPosition());
        assertEquals(TileType.LAVA, reloaded.getTile(4, 3).getType());
        assertEquals(TileType.ICE, reloaded.getTile(5, 3).getType());
        assertEquals(TileType.LASER, reloaded.getTile(6, 3).getType());
        assertEquals(PowerUpType.FIRE_UP, reloaded.getTile(2, 2).getPowerUp().getType());

        DestructibleBlock dBlock = (DestructibleBlock) reloaded.getBlock(new Position(2, 1));
        assertNotNull(dBlock.getHiddenPowerUp());
        assertEquals(PowerUpType.REMOTE_DETONATOR, dBlock.getHiddenPowerUp().getType());

        assertEquals(1, repo.listMaps().size());
        assertTrue(repo.listMaps().get(0).valid());
    }

    @Test
    void copyConstructorIsolatesEditsFromOriginalMap() {
        MapMaker original = buildValidMaker();
        MapMaker copy = new MapMaker(original.getGameMap());

        copy.setPlayerSpawn(2, 3);
        assertEquals(new Position(1, 1), original.getGameMap().getPlayerSpawn());
        assertEquals(new Position(2, 3), copy.getGameMap().getPlayerSpawn());
    }
}
