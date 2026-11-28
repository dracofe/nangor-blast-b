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
        GameConfig c = loadFrom("player.lives=5\nplayer.bombCount=2\nplayer.bombRange=3\n"
                + "game.timeLimit=120\nmap.path=maps/x.txt\n");
        assertEquals(5, c.getPlayerLives());
        assertEquals(2, c.getBombCount());
        assertEquals(3, c.getBombRange());
        assertEquals(120, c.getTimeLimit());
        assertEquals("maps/x.txt", c.getMapPath());
    }

    @Test
    void missingFileFallsBackToDefaults() {
        GameConfig c = GameConfig.load(dir.resolve("tidak-ada.properties").toString());
        GameConfig defaults = new GameConfig();
        assertEquals(defaults.getPlayerLives(), c.getPlayerLives());
        assertEquals(defaults.getMapPath(), c.getMapPath());
    }

    @Test
    void invalidNumbersFallBackPerKey() throws IOException {
        GameConfig c = loadFrom("player.lives=abc\nplayer.bombCount=-1\nplayer.bombRange=0\ngame.timeLimit=60\n");
        GameConfig defaults = new GameConfig();
        assertEquals(defaults.getPlayerLives(), c.getPlayerLives());
        assertEquals(defaults.getBombCount(), c.getBombCount());
        assertEquals(defaults.getBombRange(), c.getBombRange());
        assertEquals(60, c.getTimeLimit());
    }

    @Test
    void blankMapPathKeepsDefault() throws IOException {
        GameConfig c = loadFrom("map.path=   \n");
        assertEquals(new GameConfig().getMapPath(), c.getMapPath());
    }

    @Test
    void shippedConfigFileLoads() {
        // config/game.properties di repo harus selalu bisa dibaca (test dijalankan dari root project)
        GameConfig c = GameConfig.load();
        assertEquals("config/maps/default-map.txt", c.getMapPath());
    }
}
