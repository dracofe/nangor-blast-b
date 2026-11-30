package nangorblast.core;

import nangorblast.bomb.Bomb;
import nangorblast.bomb.Explosion;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyManager;
import nangorblast.engine.ScoreManager;
import nangorblast.map.GameMap;
import nangorblast.map.Tile;
import nangorblast.map.block.Block;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class GameContext {
    private final GameConfig config;
    private final GameMap map;
    private final Player player;
    private final ScoreManager scoreManager;
    private final Lock lock;

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Bomb> bombs = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();

    private EnemyManager enemyManager;
    private int score;
    private int remainingTime;

    public GameContext(GameMap map, Player player) {
        this(GameConfig.defaults(), map, player, new ScoreManager(), new ReentrantLock());
    }

    public GameContext(GameConfig config, GameMap map, Player player, ScoreManager scoreManager, Lock lock) {
        if (config == null || scoreManager == null || lock == null) {
            throw new IllegalArgumentException("config, scoreManager, dan lock tidak boleh null");
        }
        this.config = config;
        this.map = map;
        this.player = player;
        this.scoreManager = scoreManager;
        this.lock = lock;
        this.score = 0;
        this.remainingTime = config.getTimeLimitSec();
    }

    public GameConfig getConfig() {
        return config;
    }

    public GameMap getMap() {
        return map;
    }

    public Player getPlayer() {
        return player;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public Lock getLock() {
        return lock;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public List<Bomb> getBombs() {
        return bombs;
    }

    public List<Explosion> getExplosions() {
        return explosions;
    }

    public List<Block> getBlocks() {
        List<Block> active = new ArrayList<>();
        for (Block block : map.getBlocks()) {
            if (block.isActive()) {
                active.add(block);
            }
        }
        return active;
    }

    public List<PowerUp> getPowerUps() {
        List<PowerUp> available = new ArrayList<>();
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Tile tile = map.getTile(x, y);
                if (tile.hasPowerUp()) {
                    available.add(tile.getPowerUp());
                }
            }
        }
        return available;
    }

    public EnemyManager getEnemyManager() {
        return enemyManager;
    }

    void setEnemyManager(EnemyManager enemyManager) {
        this.enemyManager = enemyManager;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        if (score < 0) {
            throw new IllegalArgumentException("score tidak boleh negatif");
        }
        this.score = score;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = Math.max(0, remainingTime);
    }
}
