package nangorblast.enemy.boss;

import nangorblast.common.Position;

import java.util.Set;

/** One use of an attack pattern: a warning, then an active part that can hit the player once */
public abstract class BossAttack {
    protected AttackPattern pattern;
    protected double warningLeft;
    protected double activeLeft;
    protected boolean playerHit;

    private boolean hitTaken;
    private boolean finished;

    public BossAttack(AttackPattern pattern, double duration) {
        this.pattern = pattern;
        this.warningLeft = BossEnemy.WARNING_SEC;
        this.activeLeft = duration;
        this.playerHit = false;
        this.hitTaken = false;
        this.finished = false;
    }

    public void update(double dt, Position playerPos) {
        if (finished) {
            return;
        }
        if (warningLeft > 0) {
            warningLeft = warningLeft - dt;
            if (warningLeft > 0) {
                return;
            }
            warningLeft = 0;
        } else {
            activeLeft = activeLeft - dt;
            onActiveTick(dt);
        }
        if (!playerHit && playerPos != null && getActiveTiles().contains(playerPos)) {
            playerHit = true;
        }
        if (activeLeft <= 0) {
            finished = true;
        }
    }

    /** Extra work each active tick, projectiles move here */
    protected void onActiveTick(double dt) {
    }

    /** Returns true only the first time after the player was hit */
    public boolean takePlayerHit() {
        if (playerHit && !hitTaken) {
            hitTaken = true;
            return true;
        }
        return false;
    }

    public boolean isWarning() {
        return !finished && warningLeft > 0;
    }

    public boolean isActive() {
        return !finished && warningLeft <= 0;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean wasPlayerHit() {
        return playerHit;
    }

    public AttackPattern getPattern() {
        return pattern;
    }

    /** Tiles shown as a warning, empty when not warning */
    public abstract Set<Position> getWarningTiles();

    /** Tiles that hurt right now, empty when not active */
    public abstract Set<Position> getActiveTiles();
}
