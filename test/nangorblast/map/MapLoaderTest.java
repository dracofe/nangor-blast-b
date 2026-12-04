package nangorblast.map;

import nangorblast.TestMaps;
import nangorblast.common.InvalidMapException;
import nangorblast.common.MapLoadException;
import nangorblast.common.Position;
import nangorblast.map.block.DestructibleBlock;
import nangorblast.powerup.PowerUpType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapLoaderTest {
    private final MapLoader loader = new MapLoader();

    @Test
    void loadsSpawnsAndExit() {
        GameMap map = loader.loadFromString(TestMaps.VALID);
        assertEquals(new Position(1, 1), map.getPlayerSpawn());
        assertEquals(5, map.getNormalEnemySpawns().size());
        assertEquals(new Position(11, 8), map.getBossSpawn());
        assertEquals(new Position(12, 8), map.getExitPosition());
    }

    @Test
    void ignoresCommentLines() {
        GameMap map = loader.loadFromString("; komentar\n// komentar\n" + TestMaps.VALID);
        assertEquals(new Position(1, 1), map.getPlayerSpawn());
    }

    @Test
    void wrongEnemyCountIsInvalidMap() {
        InvalidMapException e = assertThrows(InvalidMapException.class,
                () -> loader.loadFromString(TestMaps.FOUR_ENEMIES));
        assertFalse(e.getValidationErrors().isEmpty());
    }

    @Test
    void wrongHeightIsLoadError() {
        String nineRows = TestMaps.VALID.substring(TestMaps.VALID.indexOf('\n') + 1);
        assertThrows(MapLoadException.class, () -> loader.loadFromString(nineRows));
    }

    @Test
    void unknownSymbolIsLoadError() {
        assertThrows(MapLoadException.class, () -> loader.loadFromString(TestMaps.VALID.replaceFirst("P", "?")));
    }

    @Test
    void renderMatchesSource() {
        assertEquals(TestMaps.VALID, loader.loadFromString(TestMaps.VALID).renderToString());
    }

    @Test
    void parsesExposedAndHiddenPowerUps() {
        String custom = String.join("\n",
                "##############",
                "#P+fsrhD.....#",
                "#E.E.E.E.E...#",
                "#............#",
                "#............#",
                "#............#",
                "#............#",
                "#............#",
                "#..........BX#",
                "##############",
                "; hidden-powerup 7,1=r");
        GameMap map = loader.loadFromString(custom);
        assertEquals(PowerUpType.BOMB_UP, map.getTile(2, 1).getPowerUp().getType());
        assertEquals(PowerUpType.FIRE_UP, map.getTile(3, 1).getPowerUp().getType());
        assertEquals(PowerUpType.SPEED_UP, map.getTile(4, 1).getPowerUp().getType());
        assertEquals(PowerUpType.REMOTE_DETONATOR, map.getTile(5, 1).getPowerUp().getType());
        assertEquals(PowerUpType.HEART, map.getTile(6, 1).getPowerUp().getType());
        DestructibleBlock d = (DestructibleBlock) map.getBlock(new Position(7, 1));
        assertEquals(PowerUpType.REMOTE_DETONATOR, d.getHiddenPowerUp().getType());
    }

    @Test
    void rejectsDuplicatePlayerBossOrExitSymbols() {
        String twoPlayers = TestMaps.VALID.replaceFirst("\\.", "P");
        InvalidMapException ex = assertThrows(InvalidMapException.class, () -> loader.loadFromString(twoPlayers));
        assertTrue(ex.getValidationErrors().stream().anyMatch(e -> e.contains("Player")), ex.getMessage());
    }
}
