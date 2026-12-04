package nangorblast.player;

import nangorblast.bomb.BombType;
import nangorblast.common.Direction;
import nangorblast.common.Entity;
import nangorblast.common.Position;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;

public class Player extends Entity {
    private static final Logger LOG = Logger.getLogger(Player.class.getName());
    private static final double EPSILON = 1e-9;

    public static final int MAX_LIVES = 5;
    public static final int INITIAL_BOMB_CAPACITY = 1;
    public static final int MAX_BOMB_CAPACITY = 3;
    public static final int INITIAL_BLAST_RANGE = 1;
    public static final int MAX_BLAST_RANGE = 5;
    public static final double DEFAULT_SPEED = 6.0;
    public static final double INVULNERABLE_SEC = 1.5;

    private final Position spawnPoint;
    private final Set<Object> activeDamageSources = new HashSet<>();
    private GameWorld world;
    private Direction direction = Direction.DOWN;
    private int lives;
    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private double speed = DEFAULT_SPEED;
    private double moveCooldown;
    private double invulnerableTime;
    private boolean remoteUnlocked;
    private BombType selectedBomb = BombType.NORMAL;
    private Runnable onLose = () -> { };

    public Player(Position position, int lives) {
        this(position, lives, INITIAL_BOMB_CAPACITY, INITIAL_BLAST_RANGE);
    }

    public Player(Position position, int lives, int bombCapacity, int blastRange) {
        super(Objects.requireNonNull(position, "position tidak boleh null"));
        if (lives <= 0) {
            throw new IllegalArgumentException("lives harus > 0: " + lives);
        }
        this.spawnPoint = position;
        if (bombCapacity <= 0 || blastRange <= 0) {
            throw new IllegalArgumentException("bombCapacity dan blastRange harus > 0");
        }
        this.lives = Math.min(MAX_LIVES, lives);
        this.bombCapacity = Math.min(MAX_BOMB_CAPACITY, bombCapacity);
        this.blastRange = Math.min(MAX_BLAST_RANGE, blastRange);
    }

    public synchronized void setWorld(GameWorld world) {
        this.world = Objects.requireNonNull(world, "world tidak boleh null");
    }

    public synchronized void update(double dt) {
        moveCooldown = countDown(moveCooldown, dt);
        invulnerableTime = countDown(invulnerableTime, dt);
    }

    private static double countDown(double value, double dt) {
        double next = value - dt;
        return next <= EPSILON ? 0 : next;
    }

    public synchronized MoveResult move(Direction target) {
        Objects.requireNonNull(target, "arah tidak boleh null");
        if (lives <= 0) {
            return MoveResult.DEAD;
        }
        if (moveCooldown > 0) {
            return MoveResult.TOO_FAST;
        }
        if (world == null) {
            return MoveResult.BLOCKED;
        }
        Position from = position;
        Position to = world.applyTileEffect(from.move(target), target);
        if (!world.isInBounds(to) || !world.isWalkable(to)) {
            return MoveResult.BLOCKED;
        }
        position = to;
        direction = target;
        moveCooldown = 1.0 / (speed * world.speedModifier(from));
        world.onPlayerMoved(from, to);
        return MoveResult.MOVED;
    }

    public boolean takeDamage() {
        return takeDamage(null, "Enemy");
    }

    public synchronized boolean takeDamage(Object activationId, String cause) {
        Objects.requireNonNull(cause, "cause tidak boleh null");
        if (lives <= 0 || invulnerableTime > 0) {
            return false;
        }
        if (activationId != null && !activeDamageSources.add(activationId)) {
            return false;
        }
        lives--;
        LOG.info("Player terkena " + cause + ", nyawa tersisa " + lives);
        if (lives <= 0) {
            active = false;
            onLose.run();
        } else {
            respawn();
        }
        return true;
    }

    public synchronized void endDamageSource(Object activationId) {
        activeDamageSources.remove(activationId);
    }

    private void respawn() {
        Position from = position;
        position = findNearestFreeTile();
        direction = Direction.DOWN;
        moveCooldown = 0;
        invulnerableTime = INVULNERABLE_SEC;
        if (world != null) {
            world.onPlayerRespawned(from, position);
        }
    }

    private Position findNearestFreeTile() {
        if (world == null) {
            return spawnPoint;
        }
        Deque<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();
        queue.add(spawnPoint);
        visited.add(spawnPoint);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (world.isWalkable(current)) {
                return current;
            }
            for (Direction d : Direction.values()) {
                Position next = current.move(d);
                if (world.isInBounds(next) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return spawnPoint;
    }

    public synchronized boolean canPlaceBomb() {
        return lives > 0 && activeBombs < bombCapacity;
    }

    public synchronized boolean onBombPlaced() {
        if (!canPlaceBomb()) {
            return false;
        }
        activeBombs++;
        return true;
    }

    public synchronized void onBombExploded() {
        activeBombs = Math.max(0, activeBombs - 1);
    }

    public synchronized void increaseBombCapacity() {
        bombCapacity = Math.min(MAX_BOMB_CAPACITY, bombCapacity + 1);
    }

    public synchronized void increaseBlastRange() {
        blastRange = Math.min(MAX_BLAST_RANGE, blastRange + 1);
    }

    public synchronized void increaseLives() {
        if (lives > 0 && lives < MAX_LIVES) {
            lives++;
        }
    }

    public synchronized void unlockRemote() {
        remoteUnlocked = true;
    }

    public synchronized boolean selectBomb(BombType type) {
        if (type == BombType.REMOTE && !remoteUnlocked) {
            return false;
        }
        selectedBomb = Objects.requireNonNull(type, "type tidak boleh null");
        return true;
    }

    public synchronized BombType getSelectedBomb() {
        return selectedBomb;
    }

    public synchronized void increaseSpeed() {
        speed = Math.min(DEFAULT_SPEED * 2, speed + DEFAULT_SPEED * 0.5);
    }

    public synchronized void setSpeed(double speed) {
        if (!(speed > 0) || Double.isInfinite(speed)) {
            throw new IllegalArgumentException("speed harus > 0: " + speed);
        }
        this.speed = speed;
    }

    public synchronized void setOnLose(Runnable callback) {
        this.onLose = Objects.requireNonNull(callback, "callback tidak boleh null");
    }

    @Override
    public synchronized Position getPosition() {
        return position;
    }

    @Override
    public synchronized void setPosition(Position position) {
        super.setPosition(position);
    }

    @Override
    public synchronized boolean isActive() {
        return active;
    }

    @Override
    public synchronized void setActive(boolean active) {
        super.setActive(active);
    }

    public synchronized Direction getDirection() {
        return direction;
    }

    public synchronized int getLives() {
        return lives;
    }

    public synchronized int getBombCapacity() {
        return bombCapacity;
    }

    public synchronized int getActiveBombs() {
        return activeBombs;
    }

    public synchronized int getBlastRange() {
        return blastRange;
    }

    public synchronized double getSpeed() {
        return speed;
    }

    public synchronized boolean isInvulnerable() {
        return invulnerableTime > 0;
    }

    public synchronized boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    public synchronized boolean isAlive() {
        return lives > 0;
    }
}
