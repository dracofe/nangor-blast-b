package nangorblast.enemy;

import nangorblast.common.GameEntity;
import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.engine.Updatable;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Base class for every enemy (normal enemies and bosses)
 * Movement only uses dt from the game loop: speed s means one step every 1/s seconds
 */
public abstract class Enemy extends GameEntity implements Damageable, Updatable {
    private static final Logger LOG = Logger.getLogger(Enemy.class.getName());

    protected int health;
    protected double speed;
    protected int scoreValue;
    protected double moveTimer;

    private final List<Object> hitSources = new ArrayList<>();

    /** Creates an enemy at spawn position p. Speed is in tiles per second (0 = never walks) */
    public Enemy(Position p, int health, double speed, int score) {
        super(p);
        this.health = health;
        this.speed = speed;
        this.scoreValue = score;
        this.moveTimer = secondsPerTile();
    }

    /** Called by the game loop. Gets the player position and a collision checker, then calls act() */
    @Override
    public void update(GameContext ctx, double dt) {
        if (ctx == null || !isActive()) {
            return;
        }
        Position playerPos = null;
        if (ctx.getPlayer() != null) {
            playerPos = ctx.getPlayer().getPosition();
        }
        act(dt, MapCollisionChecker.of(ctx), playerPos);
    }

    /** One tick of this enemy's behaviour. playerPos may be null */
    public abstract void act(double dt, CollisionChecker col, Position playerPos);

    /** Character used to draw this enemy on the map */
    public abstract char getSymbol();

    /** Counts down the move timer. Returns true (and restarts the timer) when the enemy may step */
    protected boolean readyToMove(double dt) {
        if (speed <= 0) {
            return false;
        }
        moveTimer = moveTimer - dt;
        if (moveTimer > 0) {
            return false;
        }
        moveTimer = secondsPerTile();
        return true;
    }

    /** Moves one tile to target if it is adjacent and walkable. Returns true if the enemy moved */
    protected boolean tryMove(Position target, CollisionChecker col) {
        if (target == null) {
            return false;
        }
        if (position.manhattanDistance(target) != 1) {
            return false;
        }
        if (!col.isWalkableForEnemy(target)) {
            return false;
        }
        LOG.fine(getClass().getSimpleName() + " moves " + position + " -> " + target);
        position = target;
        return true;
    }

    /** Lowers health by amount. Reaching 0 defeats the enemy */
    @Override
    public void takeDamage(int amount) {
        if (!isAlive() || amount <= 0) {
            return;
        }
        health = health - amount;
        if (health < 0) {
            health = 0;
        }
        LOG.fine(getClass().getSimpleName() + " took " + amount + " damage, health=" + health);
        if (health == 0) {
            onDefeated();
        }
    }

    /** Called once when health reaches 0. */
    protected void onDefeated() {
        setActive(false);
        LOG.info(getClass().getSimpleName() + " defeated at " + position);
    }

    /** Remembers that source (an explosion) hit this enemy. Returns false if it already did */
    public boolean markHitBy(Object source) {
        if (source == null) {
            return false;
        }
        for (Object s : hitSources) {
            if (s == source) {
                return false;
            }
        }
        hitSources.add(source);
        return true;
    }

    @Override
    public boolean isAlive() {
        return health > 0;
    }

    public int getHealth() {
        return health;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public double getSpeed() {
        return speed;
    }

    /** Seconds needed to walk one tile (0 if the enemy does not walk) */
    protected double secondsPerTile() {
        if (speed > 0) {
            return 1.0 / speed;
        } else {
            return 0;
        }
    }
}
