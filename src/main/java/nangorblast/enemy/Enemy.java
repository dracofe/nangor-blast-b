package nangorblast.enemy;

import nangorblast.common.CollisionChecker;

import nangorblast.bomb.BombType;
import nangorblast.common.Damageable;
import nangorblast.common.GameEntity;
import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.engine.Updatable;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/** Base class for all enemies. Speed is in tiles per second */
public abstract class Enemy extends GameEntity implements Damageable, Updatable {
    private static final Logger LOG = Logger.getLogger(Enemy.class.getName());

    protected int health;
    protected double speed;
    protected int scoreValue;
    protected double moveTimer;

    private final List<Object> hitSources = new ArrayList<>();

    public Enemy(Position p, int health, double speed, int score) {
        super(p);
        this.health = health;
        this.speed = speed;
        this.scoreValue = score;
        this.moveTimer = secondsPerTile();
    }

    // TEMP (Person 4), GameContext.getPlayer() (Person 5)
    @Override
    public void update(GameContext ctx, double dt) {
        if (ctx == null || !isActive()) {
            return;
        }
        Position playerPos = null;
        if (ctx.getPlayer() != null) {
            playerPos = ctx.getPlayer().getPosition();
        }
        act(dt, EnemyCollisionChecker.of(ctx), playerPos);
    }

    /** One tick of enemy logic */
    public abstract void act(double dt, CollisionChecker col, Position playerPos);

    public abstract char getSymbol();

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

    protected boolean tryMove(Position target, CollisionChecker col) {
        if (target == null) {
            return false;
        }
        if (position.manhattanDistance(target) != 1) {
            return false;
        }
        if (!col.isWalkable(target)) {
            return false;
        }
        LOG.fine(getClass().getSimpleName() + " moves " + position + " -> " + target);
        position = target;
        return true;
    }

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

    protected void onDefeated() {
        setActive(false);
        LOG.info(getClass().getSimpleName() + " defeated at " + position);
    }

    /** Damage from one explosion, the boss overrides this */
    public int explosionDamage(BombType type) {
        return 1;
    }

    /** Returns false if this explosion already hit the enemy */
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

    protected double secondsPerTile() {
        if (speed > 0) {
            return 1.0 / speed;
        } else {
            return 0;
        }
    }
}
