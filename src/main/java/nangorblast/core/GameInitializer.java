package nangorblast.core;

import nangorblast.common.GameException;
import nangorblast.common.GameInitializationException;
import nangorblast.common.Position;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyFactory;
import nangorblast.enemy.EnemyManager;
import nangorblast.enemy.boss.BossEnemy;
import nangorblast.engine.ScoreManager;
import nangorblast.map.GameMap;
import nangorblast.map.MapLoader;
import nangorblast.map.Tile;
import nangorblast.patterns.EventBus;
import nangorblast.patterns.GameInitializedEvent;
import nangorblast.player.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

/**
 * F00 Game Initialization: memuat map dari config, membuat player dan semua enemy di posisi spawn,
 * memeriksa kondisi awal, lalu menyerahkan {@link GameContext} yang siap dijalankan game loop.
 *
 * Restart memuat ulang map dari file dan membangun GameContext baru. Cara ini dipilih karena
 * GameMap.reset() tidak bisa mengembalikan semua isi tile (power-up yang sudah keluar, gate, dsb.),
 * sedangkan file map selalu berisi kondisi awal yang benar.
 */
public class GameInitializer {
    private static final Logger LOG = Logger.getLogger(GameInitializer.class.getName());

    /** 5 normal enemy + 1 boss. */
    public static final int EXPECTED_ENEMY_COUNT = EnemyFactory.NORMAL_ENEMY_COUNT + 1;

    private final GameConfig config;
    private final MapLoader mapLoader;
    private final EnemyFactory enemyFactory;
    private final EventBus eventBus;

    private GameContext current;

    public GameInitializer(GameConfig config) {
        this(config, new MapLoader(), new EnemyFactory(config), new EventBus());
    }

    /** Dependency di-inject supaya bisa diganti di test (misal EnemyFactory dengan Random ber-seed). */
    public GameInitializer(GameConfig config, MapLoader mapLoader, EnemyFactory enemyFactory, EventBus eventBus) {
        if (config == null || mapLoader == null || enemyFactory == null || eventBus == null) {
            throw new IllegalArgumentException("Semua dependency GameInitializer wajib diisi");
        }
        this.config = config;
        this.mapLoader = mapLoader;
        this.enemyFactory = enemyFactory;
        this.eventBus = eventBus;
    }

    /** Start pertama. Memanggilnya lagi sama dengan restart, tapi event-nya ditandai bukan restart. */
    public GameContext initialize() {
        return build(false);
    }

    /**
     * Membuang sesi lama dan membuat sesi baru dari map dan config yang sama.
     * Kalau restart gagal (misal file map dihapus saat game jalan), sesi lama tetap tersimpan
     * di {@link #getCurrent()} dan exception dilempar ke pemanggil.
     */
    public GameContext restart() {
        return build(current != null);
    }

    /** Sesi terakhir yang berhasil dibuat, atau null kalau belum pernah. */
    public GameContext getCurrent() {
        return current;
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    public GameConfig getConfig() {
        return config;
    }

    private GameContext build(boolean isRestart) {
        LOG.info((isRestart ? "Restart" : "Inisialisasi") + " game dengan " + config);

        GameMap map = loadMap();
        Player player = createPlayer(map);
        GameContext ctx = new GameContext(config, map, player, new ScoreManager(), new ReentrantLock());
        spawnEnemies(ctx);

        List<String> errors = checkInitialState(ctx);
        if (!errors.isEmpty()) {
            throw new GameInitializationException("Kondisi awal game tidak valid: " + String.join("; ", errors));
        }

        current = ctx;
        eventBus.publish(new GameInitializedEvent(ctx, isRestart));
        LOG.info("Game siap: player di " + player.getPosition() + ", " + ctx.getEnemies().size() + " enemy");
        return ctx;
    }

    private GameMap loadMap() {
        String path = config.getMapPath();
        try {
            return mapLoader.loadFromFile(path);
        } catch (GameException e) {
            // MapLoadException (file/format) dan InvalidMapException (aturan map) sama-sama GameException
            throw new GameInitializationException("Map '" + path + "' gagal dimuat: " + e.getMessage(), e);
        }
    }

    private Player createPlayer(GameMap map) {
        Position spawn = map.getPlayerSpawn();
        Player player = new Player(spawn, config.getPlayerLives());
        Tile tile = map.getTile(spawn);
        if (tile != null) {
            tile.setHasPlayer(true);
        }
        return player;
    }

    private void spawnEnemies(GameContext ctx) {
        List<Enemy> enemies;
        try {
            enemies = enemyFactory.createAll(ctx.getMap());
        } catch (GameException e) {
            throw new GameInitializationException("Enemy gagal dibuat: " + e.getMessage(), e);
        }
        EnemyManager manager = new EnemyManager(ctx, ctx.getLock(), ctx.getScoreManager());
        manager.addEnemies(enemies);
        ctx.setEnemyManager(manager);
    }

    /**
     * Pemeriksaan setelah semua objek dibuat. MapValidator sudah memeriksa isi file map;
     * yang dicek di sini adalah hasil gabungan modul (player, enemy, skor) sebelum game loop mulai.
     */
    List<String> checkInitialState(GameContext ctx) {
        List<String> errors = new ArrayList<>();
        GameMap map = ctx.getMap();
        Player player = ctx.getPlayer();

        if (player == null) {
            errors.add("player belum dibuat");
        } else {
            if (!player.isActive()) {
                errors.add("player tidak aktif di awal game");
            }
            if (player.getLives() != config.getPlayerLives()) {
                errors.add("nyawa player " + player.getLives() + ", seharusnya " + config.getPlayerLives());
            }
            if (!map.getPlayerSpawn().equals(player.getPosition())) {
                errors.add("player di " + player.getPosition() + ", bukan di spawn " + map.getPlayerSpawn());
            }
        }

        List<Enemy> enemies = ctx.getEnemies();
        if (enemies.size() != EXPECTED_ENEMY_COUNT) {
            errors.add("jumlah enemy " + enemies.size() + ", seharusnya " + EXPECTED_ENEMY_COUNT);
        }

        int bossCount = 0;
        Set<Position> enemyPositions = new HashSet<>();
        for (Enemy e : enemies) {
            if (e instanceof BossEnemy) {
                bossCount++;
            }
            if (!e.isActive() || !e.isAlive()) {
                errors.add(e.getClass().getSimpleName() + " di " + e.getPosition() + " sudah mati sebelum game mulai");
            }
            if (!enemyPositions.add(e.getPosition())) {
                errors.add("dua enemy di posisi yang sama: " + e.getPosition());
            }
            if (player != null && e.getPosition().equals(player.getPosition())) {
                errors.add("enemy di posisi spawn player " + e.getPosition());
            }
        }
        if (bossCount != 1) {
            errors.add("jumlah boss " + bossCount + ", seharusnya 1");
        }

        if (ctx.getScoreManager().getScore() != 0) {
            errors.add("skor awal " + ctx.getScoreManager().getScore() + ", seharusnya 0");
        }
        if (!ctx.getBombs().isEmpty() || !ctx.getExplosions().isEmpty()) {
            errors.add("masih ada bomb atau ledakan dari sesi sebelumnya");
        }
        return errors;
    }
}
