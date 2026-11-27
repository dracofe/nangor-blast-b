package nangorblast.enemy.boss;

import nangorblast.bomb.BombType;
import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.CollisionChecker;
import nangorblast.enemy.Enemy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.logging.Logger;

/** Stationary boss that loops IDLE, WARNING, ATTACKING, COOLDOWN until defeated */
public abstract class BossEnemy extends Enemy {
    private static final Logger LOG = Logger.getLogger(BossEnemy.class.getName());

    public static final double WARNING_SEC = 1.0;
    public static final double COOLDOWN_SEC = 5.0;
    public static final double VULNERABLE_SEC = 4.0;

    protected int maxHealth;
    protected int currentPhase;
    protected Direction direction;
    protected AttackPattern attackPattern;
    protected boolean vulnerable;
    protected BossState state;
    protected double stateTimer;
    protected BossAttack currentAttack;
    protected Random random;
    protected AttackPattern lastPattern;

    private boolean pendingPlayerHit;

    public BossEnemy(Position p, int maxHealth, int score, Random random) {
        super(p, maxHealth, 0, score);
        this.maxHealth = maxHealth;
        this.currentPhase = 1;
        this.direction = Direction.DOWN;
        this.vulnerable = false;
        this.state = BossState.IDLE;
        this.stateTimer = 0;
        this.random = random;
        this.pendingPlayerHit = false;
    }

    /** The patterns this boss can use */
    protected abstract List<AttackPattern> getPatterns();

    /** Template method: the cycle is the same for every boss, only the patterns differ */
    @Override
    public final void act(double dt, CollisionChecker col, Position playerPos) {
        if (state == BossState.DEFEATED || !isActive()) {
            return;
        }
        if (state == BossState.IDLE) {
            startWarning(col, playerPos);
        } else if (state == BossState.WARNING || state == BossState.ATTACKING) {
            currentAttack.update(dt, playerPos);
            if (currentAttack.takePlayerHit()) {
                pendingPlayerHit = true;
            }
            if (currentAttack.isFinished()) {
                startCooldown();
            } else if (state == BossState.WARNING && currentAttack.isActive()) {
                startAttack();
            }
        } else if (state == BossState.COOLDOWN) {
            stateTimer = stateTimer - dt;
            if (vulnerable && stateTimer <= COOLDOWN_SEC - VULNERABLE_SEC) {
                vulnerable = false;
            }
            if (stateTimer <= 0) {
                state = BossState.IDLE;
            }
        }
    }

    /** Random usable pattern, never the same one twice in a row unless it is the only choice */
    protected AttackPattern choosePattern(CollisionChecker col, Position playerPos) {
        List<AttackPattern> usable = new ArrayList<AttackPattern>();
        for (AttackPattern p : getPatterns()) {
            if (p.canUse(this, col, playerPos)) {
                usable.add(p);
            }
        }
        if (usable.isEmpty()) {
            return null;
        }
        List<AttackPattern> choices = new ArrayList<AttackPattern>();
        for (AttackPattern p : usable) {
            if (p != lastPattern) {
                choices.add(p);
            }
        }
        if (choices.isEmpty()) {
            choices = usable;
        }
        return choices.get(random.nextInt(choices.size()));
    }

    protected void startWarning(CollisionChecker col, Position playerPos) {
        facePlayer(playerPos);
        AttackPattern p = choosePattern(col, playerPos);
        if (p == null) {
            return;
        }
        attackPattern = p;
        lastPattern = p;
        currentAttack = p.createAttack(this, col, playerPos);
        state = BossState.WARNING;
        LOG.info(getClass().getSimpleName() + " warns " + p.getName() + " facing " + direction);
    }

    protected void startAttack() {
        state = BossState.ATTACKING;
        LOG.fine(getClass().getSimpleName() + " attacks with " + attackPattern.getName());
    }

    protected void startCooldown() {
        state = BossState.COOLDOWN;
        stateTimer = COOLDOWN_SEC;
        vulnerable = attackPattern.makesBossVulnerable();
        currentAttack = null;
        LOG.fine(getClass().getSimpleName() + " cooldown, vulnerable=" + vulnerable);
    }

    /** Turns toward the player on the axis with the bigger distance, a tie goes horizontal */
    protected void facePlayer(Position playerPos) {
        if (playerPos == null) {
            return;
        }
        int dx = playerPos.getX() - position.getX();
        int dy = playerPos.getY() - position.getY();
        if (dx == 0 && dy == 0) {
            return;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            if (dx > 0) {
                direction = Direction.RIGHT;
            } else {
                direction = Direction.LEFT;
            }
        } else {
            if (dy > 0) {
                direction = Direction.DOWN;
            } else {
                direction = Direction.UP;
            }
        }
    }

    @Override
    public void takeDamage(int amount) {
        super.takeDamage(amount);
        checkPhaseTransition();
    }

    protected void checkPhaseTransition() {
        if (currentPhase == 1 && isAlive() && health <= maxHealth / 2) {
            currentPhase = 2;
            LOG.info(getClass().getSimpleName() + " enters phase 2");
        }
    }

    @Override
    protected void onDefeated() {
        super.onDefeated();
        state = BossState.DEFEATED;
        currentAttack = null;
        vulnerable = false;
    }

    /** 0 unless vulnerable, then PUMPED = 2 and the others = 1 */
    @Override
    public int explosionDamage(BombType type) {
        if (!vulnerable) {
            return 0;
        }
        if (type == BombType.PUMPED) {
            return 2;
        }
        return 1;
    }

    /** Returns true once after an attack hit the player */
    public boolean pollPlayerHit() {
        if (pendingPlayerHit) {
            pendingPlayerHit = false;
            return true;
        }
        return false;
    }

    public Set<Position> getWarningTiles() {
        if (currentAttack == null) {
            return new HashSet<Position>();
        }
        return currentAttack.getWarningTiles();
    }

    public Set<Position> getAttackTiles() {
        if (currentAttack == null) {
            return new HashSet<Position>();
        }
        return currentAttack.getActiveTiles();
    }

    public boolean isVulnerable() {
        return vulnerable;
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    public BossState getState() {
        return state;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public BossAttack getCurrentAttack() {
        return currentAttack;
    }

    public AttackPattern getLastPattern() {
        return lastPattern;
    }

    public Random getRandom() {
        return random;
    }
}
