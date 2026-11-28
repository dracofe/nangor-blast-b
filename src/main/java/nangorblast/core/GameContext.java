package nangorblast.core;

import nangorblast.bomb.Bomb;
import nangorblast.bomb.Explosion;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyManager;
import nangorblast.engine.ScoreManager;
import nangorblast.map.GameMap;
import nangorblast.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * State satu sesi permainan: map, player, enemy, bomb, ledakan, skor, dan lock bersama.
 * Dibuat oleh {@link GameInitializer}; restart membuat GameContext baru, bukan mereset yang lama.
 *
 * List di sini mutable dan tidak thread-safe sendiri. Thread yang membaca atau mengubahnya
 * harus memegang {@link #getLock()}, sama seperti yang dilakukan EnemyManager.
 */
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

    /** Dipakai test modul lain yang cuma butuh map dan player. */
    public GameContext(GameMap map, Player player) {
        this(new GameConfig(), map, player, new ScoreManager(), new ReentrantLock());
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

    /** Lock bersama untuk game loop, EnemyManager, dan modul lain yang mengubah state. */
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

    /** Null sampai GameInitializer selesai memasang enemy. */
    public EnemyManager getEnemyManager() {
        return enemyManager;
    }

    void setEnemyManager(EnemyManager enemyManager) {
        this.enemyManager = enemyManager;
    }
}
