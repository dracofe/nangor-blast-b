package nangorblast.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameConfigTest {

    @TempDir
    Path dir;

    private GameConfig loadFrom(String content) throws IOException {
        Path file = dir.resolve("game.properties");
        Files.writeString(file, content);
        return GameConfig.load(file.toString());
    }

    @Test
    void readsAllValuesFromFile() throws IOException {
        GameConfig c = loadFrom("player.lives=5\nplayer.maxBombs=2\nplayer.bombRange=3\n"
                + "game.timeLimitSec=120\ngame.tickRateMs=50\nmap.path=maps/x.txt\n");
        assertEquals(5, c.getPlayerLives());
        assertEquals(2, c.getMaxBombs());
        assertEquals(3, c.getBombRange());
        assertEquals(120, c.getTimeLimitSec());
        assertEquals(50, c.getTickRateMs());
        assertEquals("maps/x.txt", c.getMapPath());
    }

    @Test
    void missingFileFallsBackToDefaults() {
        GameConfig c = GameConfig.load(dir.resolve("tidak-ada.properties").toString());
        GameConfig defaults = GameConfig.defaults();
        assertEquals(defaults.getPlayerLives(), c.getPlayerLives());
        assertEquals(defaults.getMapPath(), c.getMapPath());
    }

    @Test
    void invalidNumbersFallBackPerKey() throws IOException {
        GameConfig c = loadFrom("player.lives=abc\nplayer.maxBombs=-1\nplayer.bombRange=0\ngame.timeLimitSec=60\ngame.tickRateMs=x\n");
        GameConfig defaults = GameConfig.defaults();
        assertEquals(defaults.getPlayerLives(), c.getPlayerLives());
        assertEquals(defaults.getMaxBombs(), c.getMaxBombs());
        assertEquals(defaults.getTickRateMs(), c.getTickRateMs());
        assertEquals(defaults.getBombRange(), c.getBombRange());
        assertEquals(60, c.getTimeLimitSec());
    }

    @Test
    void blankMapPathKeepsDefault() throws IOException {
        GameConfig c = loadFrom("map.path=   \n");
        assertEquals(new GameConfig().getMapPath(), c.getMapPath());
    }

    @Test
    void shippedConfigFileLoads() {
        GameConfig c = GameConfig.load();
        assertEquals("config/maps/default-map.txt", c.getMapPath());
    }
}
