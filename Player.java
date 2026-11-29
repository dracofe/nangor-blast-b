package game;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.*;

/**
 * F01 - Player.
 *
 * Konkurensi: state player diubah oleh beberapa thread (input keyboard, thread ledakan/enemy,
 * timer invulnerability). Semua akses state memakai satu lock (synchronized pada instance),
 * dan pemanggilan ke {@link GameWorld} dilakukan di dalam lock yang sama. Karena itu,
 * GameWorld TIDAK BOLEH memanggil balik method Player sambil memegang lock-nya sendiri
 * (mencegah deadlock akibat urutan lock terbalik).
 */
public class Player {
    private static final Logger log = LoggerFactory.getLogger(Player.class);

    // ---- Konstanta aturan (F01.1) ----
    public static final int INITIAL_LIVES = 3;
    public static final int MAX_LIVES = 5;
    public static final int INITIAL_BOMB_CAPACITY = 1;
    public static final int MAX_BOMB_CAPACITY = 3;
    public static final int INITIAL_BLAST_RANGE = 1;
    public static final int MAX_BLAST_RANGE = 5;
    public static final double DEFAULT_SPEED = 4.0;          // tile per detik
    public static final long INVULNERABLE_MS = 1500;         // 1,5 detik

    /** Satu thread daemon bernama untuk timer invulnerability (mudah dilacak di log). */
    private static final ScheduledExecutorService SCHEDULER =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "player-invulnerable-timer");
                t.setDaemon(true);
                return t;
            });

    // ---- Atribut (F01.1) ----
    private Position position;
    private Direction direction;
    private int lives;
    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private double speed;
    private boolean invulnerable;
    private boolean remoteUnlocked;

    // ---- State pendukung ----
    private final GameWorld world;
    private final Position spawnPoint;
    private final Set<Object> activeDamageSources = new HashSet<>();
    private ScheduledFuture<?> invulnerableTask;
    private long lastMoveNanos = 0;
    private Runnable onLose = () -> { };

    public Player(GameWorld world, Position spawnPoint) {
        this.world = Objects.requireNonNull(world, "world tidak boleh null");
        this.spawnPoint = Objects.requireNonNull(spawnPoint, "spawnPoint tidak boleh null");
        if (!world.isInBounds(spawnPoint)) {
            throw new IllegalArgumentException("Spawn point di luar map: " + spawnPoint);
        }
        this.position = spawnPoint;
        this.direction = Direction.DOWN;
        this.lives = INITIAL_LIVES;
        this.bombCapacity = INITIAL_BOMB_CAPACITY;
        this.activeBombs = 0;
        this.blastRange = INITIAL_BLAST_RANGE;
        this.speed = DEFAULT_SPEED;
        this.invulnerable = false;
        this.remoteUnlocked = false;
        log.info("Player dibuat di {} (nyawa={}, bomb={}, range={})",
                spawnPoint, lives, bombCapacity, blastRange);
    }

    // =====================================================================
    // F01.2.1 Pergerakan  &  F01.2.3 Aksi Player
    // =====================================================================

    /** Gerak berdasarkan tombol keyboard (W/A/S/D). Input tidak valid ditolak. */
    public synchronized MoveResult moveByKey(char key) {
        Direction d = Direction.fromKey(key);
        if (d == null) {
            log.debug("Input tombol '{}' diabaikan (tidak valid)", key);
            return MoveResult.BLOCKED;
        }
        return move(d);
    }

    /**
     * Gerak satu tile ke arah d. Kecepatan dibatasi oleh {@code speed} (tile/detik):
     * durasi antar-langkah = 1 / speed detik.
     */
    public synchronized MoveResult move(Direction d) {
        Objects.requireNonNull(d, "arah tidak boleh null");
        if (lives <= 0) {
            return MoveResult.DEAD;
        }

        long now = System.nanoTime();
        long intervalNanos = (long) (1_000_000_000L / speed);
        if (lastMoveNanos != 0 && now - lastMoveNanos < intervalNanos) {
            return MoveResult.TOO_FAST;
        }

        Position target = world.applyTileEffect(position.translate(d), d);
        if (!world.isInBounds(target) || !world.isWalkable(target)) {
            log.debug("Gerak {} dari {} ke {} terhalang", d, position, target);
            return MoveResult.BLOCKED;
        }

        position = target;
        direction = d;
        lastMoveNanos = now;
        log.debug("Player bergerak {} -> {}", d, position);
        return MoveResult.MOVED;
    }

    // =====================================================================
    // F01.2.2 Nyawa
    // =====================================================================

    /**
     * Player terkena damage (Explosion, serangan boss, Normal Enemy, hazard map).
     *
     * @param activationId id aktivasi serangan (mis. id ledakan). Selama id yang sama masih
     *                     aktif, damage tidak berulang walau player masih di area berbahaya.
     *                     Panggil {@link #endDamageSource(Object)} saat serangan selesai.
     * @return true bila nyawa benar-benar berkurang
     */
    public synchronized boolean takeDamage(Object activationId, String cause) {
        Objects.requireNonNull(cause, "cause tidak boleh null");
        if (lives <= 0) {
            return false;
        }
        if (invulnerable) {
            log.debug("Damage dari '{}' diabaikan: player invulnerable", cause);
            return false;
        }
        if (activationId != null && !activeDamageSources.add(activationId)) {
            log.debug("Damage dari '{}' diabaikan: aktivasi {} sudah mengenai player", cause, activationId);
            return false;
        }

        lives--;
        log.info("Player terkena '{}'. Nyawa tersisa: {}", cause, lives);

        if (lives <= 0) {
            log.info("Nyawa habis -> LOSE");
            cancelInvulnerability();
            onLose.run();
        } else {
            respawn();
        }
        return true;
    }

    /** Menandai satu aktivasi serangan telah selesai. */
    public synchronized void endDamageSource(Object activationId) {
        activeDamageSources.remove(activationId);
    }

    // =====================================================================
    // F01.2.4 Respawn
    // =====================================================================

    private void respawn() {
        Position target = findNearestFreeTile(spawnPoint);
        if (target == null) {
            log.warn("Tidak ada tile kosong dekat spawn, memakai spawn point {}", spawnPoint);
            target = spawnPoint;
        }
        position = target;
        lastMoveNanos = 0;
        log.info("Player respawn di {}", position);
        startInvulnerability(INVULNERABLE_MS);
    }

    /** BFS dari spawn point untuk mencari tile kosong terdekat. */
    private Position findNearestFreeTile(Position origin) {
        Deque<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();
        queue.add(origin);
        visited.add(origin);
        while (!queue.isEmpty()) {
            Position cur = queue.poll();
            if (world.isInBounds(cur) && world.isWalkable(cur)) {
                return cur;
            }
            for (Direction d : Direction.values()) {
                Position next = cur.translate(d);
                if (world.isInBounds(next) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return null;
    }

    private void startInvulnerability(long millis) {
        cancelInvulnerability();
        invulnerable = true;
        log.debug("Invulnerable selama {} ms", millis);
        invulnerableTask = SCHEDULER.schedule(this::endInvulnerability, millis, TimeUnit.MILLISECONDS);
    }

    private synchronized void endInvulnerability() {
        invulnerable = false;
        invulnerableTask = null;
        log.debug("Invulnerable berakhir");
    }

    private void cancelInvulnerability() {
        if (invulnerableTask != null) {
            invulnerableTask.cancel(false);
            invulnerableTask = null;
        }
        invulnerable = false;
    }

    // =====================================================================
    // Bomb & power-up (menjaga batas maksimum)
    // =====================================================================

    public synchronized boolean canPlaceBomb() {
        return lives > 0 && activeBombs < bombCapacity;
    }

    /** Dipanggil saat player meletakkan bom. */
    public synchronized boolean onBombPlaced() {
        if (!canPlaceBomb()) {
            return false;
        }
        activeBombs++;
        log.debug("Bom diletakkan ({}/{})", activeBombs, bombCapacity);
        return true;
    }

    /** Dipanggil saat bom milik player meledak. */
    public synchronized void onBombExploded() {
        if (activeBombs > 0) {
            activeBombs--;
        }
        log.debug("Bom meledak ({}/{})", activeBombs, bombCapacity);
    }

    public synchronized void increaseBombCapacity() {
        bombCapacity = Math.min(MAX_BOMB_CAPACITY, bombCapacity + 1);
        log.info("Kapasitas bom: {}", bombCapacity);
    }

    public synchronized void increaseBlastRange() {
        blastRange = Math.min(MAX_BLAST_RANGE, blastRange + 1);
        log.info("Jangkauan ledakan: {}", blastRange);
    }

    public synchronized void increaseLives() {
        if (lives > 0) {
            lives = Math.min(MAX_LIVES, lives + 1);
            log.info("Nyawa: {}", lives);
        }
    }

    public synchronized void unlockRemote() {
        remoteUnlocked = true;
        log.info("Remote Detonator diperoleh");
    }

    public synchronized void setSpeed(double newSpeed) {
        if (!(newSpeed > 0) || Double.isInfinite(newSpeed)) {
            throw new IllegalArgumentException("speed harus > 0: " + newSpeed);
        }
        speed = newSpeed;
    }

    /** Callback yang dipanggil ketika nyawa habis (kondisi LOSE). */
    public synchronized void setOnLose(Runnable callback) {
        this.onLose = Objects.requireNonNull(callback);
    }

    // ---- Getter (thread-safe) ----
    public synchronized Position getPosition()   { return position; }
    public synchronized Direction getDirection() { return direction; }
    public synchronized int getLives()           { return lives; }
    public synchronized int getBombCapacity()    { return bombCapacity; }
    public synchronized int getActiveBombs()     { return activeBombs; }
    public synchronized int getBlastRange()      { return blastRange; }
    public synchronized double getSpeed()        { return speed; }
    public synchronized boolean isInvulnerable() { return invulnerable; }
    public synchronized boolean isRemoteUnlocked() { return remoteUnlocked; }
    public synchronized boolean isAlive()        { return lives > 0; }
}
