package nangorblast.core;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class GameConfig {
    public static final String DEFAULT_PATH = "config/game.properties";
    private static final int DEFAULT_LIVES = 3;
    private static final int DEFAULT_BOMB_COUNT = 1;
    private static final int DEFAULT_BOMB_RANGE = 1;
    private static final int DEFAULT_TIME_LIMIT = 300; 
    private static final String DEFAULT_MAP_PATH = "config/maps/default-map.txt";
    private int playerLives;
    private int bombCount;
    private int bombRange;
    private int timeLimit;
    private String mapPath;

    public GameConfig(){
        playerLives = DEFAULT_LIVES;
        bombCount = DEFAULT_BOMB_COUNT;
        bombRange = DEFAULT_BOMB_RANGE;
        timeLimit = DEFAULT_TIME_LIMIT;
        mapPath = DEFAULT_MAP_PATH;
    }
    public static GameConfig load(String path){
        GameConfig config = new GameConfig();
        Properties props = new Properties();

        try (InputStream input = new FileInputStream(path)){
            props.load(input);
        } catch (IOException e) {
            System.out.println("[WARN] File config " + path + " tidak bisa dibaca, pakai nilai default.");
            return config;
        }

        config.playerLives = readInt(props, "player.lives", DEFAULT_LIVES);
        config.bombCount = readInt(props, "player.bombCount", DEFAULT_BOMB_COUNT);
        config.bombRange = readInt(props, "player.bombRange", DEFAULT_BOMB_RANGE);
        config.timeLimit = readInt(props, "game.timeLimit", DEFAULT_TIME_LIMIT);

        String map = props.getProperty("map.path");
        if (map != null && !map.trim().isEmpty()){
            config.mapPath = map.trim();
        }

        return config;
    }

    public static GameConfig load() {
        return load(DEFAULT_PATH);
    }
    private static int readInt(Properties props, String key, int defaultValue){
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

    public int getPlayerLives(){
        return playerLives;
    }
    public int getBombCount(){
        return bombCount;
    }

    public int getBombRange(){
        return bombRange;
    }
    public int getTimeLimit() {
        return timeLimit;
    }
    public String getMapPath() {
        return mapPath;
    }

    @Override
    public String toString() {
        return "GameConfig{lives=" + playerLives
                + ", bombCount=" + bombCount
                + ", bombRange=" + bombRange
                + ", timeLimit=" + timeLimit
                + ", mapPath=" + mapPath + "}";
    }
}
