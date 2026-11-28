package nangorblast.map;

import nangorblast.TestMaps;
import nangorblast.common.InvalidMapException;
import nangorblast.common.MapLoadException;
import nangorblast.common.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Test integrasi pemuatan map (modul Person 2) dari sisi kebutuhan F00. */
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
}
