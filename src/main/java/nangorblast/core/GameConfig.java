package nangorblast.core;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class GameConfig {
    public static final String DEFAULT_PATH = "config/game.properties";
    private static final int DEFAULT_LIVES = 3;
    private static final int DEFAULT_MAX_BOMBS = 1;
    private static final int DEFAULT_BOMB_RANGE = 1;
    private static final int DEFAULT_TIME_LIMIT_SEC = 300;
    private static final int DEFAULT_TICK_RATE_MS = 100;
    private static final String DEFAULT_MAP_PATH = "config/maps/default-map.txt";

    private int playerLives;
    private int maxBombs;
    private int bombRange;
    private int timeLimitSec;
    private int tickRateMs;
    private String mapPath;
    private boolean instantBomb;

    public GameConfig() {
        playerLives = DEFAULT_LIVES;
        maxBombs = DEFAULT_MAX_BOMBS;
        bombRange = DEFAULT_BOMB_RANGE;
        timeLimitSec = DEFAULT_TIME_LIMIT_SEC;
        tickRateMs = DEFAULT_TICK_RATE_MS;
        mapPath = DEFAULT_MAP_PATH;
    }

    public static GameConfig defaults() {
        return new GameConfig();
    }

    public static GameConfig load() {
        return load(DEFAULT_PATH);
    }

    public static GameConfig load(String path) {
        GameConfig config = new GameConfig();
        Properties props = new Properties();

        try (InputStream input = new FileInputStream(path)) {
            props.load(input);
        } catch (IOException e) {
            System.out.println("[WARN] File config " + path + " tidak bisa dibaca, pakai nilai default.");
            return config;
        }

        config.playerLives = readInt(props, "player.lives", DEFAULT_LIVES);
        config.maxBombs = readInt(props, "player.maxBombs", DEFAULT_MAX_BOMBS);
        config.bombRange = readInt(props, "player.bombRange", DEFAULT_BOMB_RANGE);
        config.timeLimitSec = readInt(props, "game.timeLimitSec", DEFAULT_TIME_LIMIT_SEC);
        config.tickRateMs = readInt(props, "game.tickRateMs", DEFAULT_TICK_RATE_MS);

        config.instantBomb = Boolean.parseBoolean(props.getProperty("game.instantBomb", "false").trim());

        String map = props.getProperty("map.path");
        if (map != null && !map.trim().isEmpty()) {
            config.mapPath = map.trim();
        }

        return config;
    }

    private static int readInt(Properties props, String key, int defaultValue) {
        String value = props.getProperty(key);
        if (value == null) {
            return defaultValue;
        }

        try {
            int result = Integer.parseInt(value.trim());
            if (result <= 0) {
                System.out.println("[WARN] " + key + " harus lebih dari 0, pakai default " + defaultValue);
                return defaultValue;
            }
            return result;
        } catch (NumberFormatException e) {
            System.out.println("[WARN] " + key + " bukan angka (" + value + "), pakai default " + defaultValue);
            return defaultValue;
        }
    }

    public int getPlayerLives() {
        return playerLives;
    }

    public int getMaxBombs() {
        return maxBombs;
    }

    public int getBombRange() {
        return bombRange;
    }

    public int getTimeLimitSec() {
        return timeLimitSec;
    }

    public int getTickRateMs() {
        return tickRateMs;
    }

    public String getMapPath() {
        return mapPath;
    }

    public void setMapPath(String mapPath) {
        if (mapPath == null || mapPath.trim().isEmpty()) {
            throw new IllegalArgumentException("mapPath tidak boleh kosong");
        }
        this.mapPath = mapPath.trim();
    }

    public boolean isInstantBomb() {
        return instantBomb;
    }

    public void setInstantBomb(boolean instantBomb) {
        this.instantBomb = instantBomb;
    }

    @Override
    public String toString() {
        return "GameConfig{lives=" + playerLives
                + ", maxBombs=" + maxBombs
                + ", bombRange=" + bombRange
                + ", timeLimitSec=" + timeLimitSec
                + ", tickRateMs=" + tickRateMs
                + ", instantBomb=" + instantBomb
                + ", mapPath=" + mapPath + "}";
    }
}
