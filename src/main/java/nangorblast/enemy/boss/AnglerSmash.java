package nangorblast.enemy.boss;

import nangorblast.common.Position;
import nangorblast.common.CollisionChecker;

/** Hits a straight line in front of the boss (3 tiles, 4 in phase 2) */
public class AnglerSmash extends AttackPattern {

    public AnglerSmash() {
        super("Angler Smash", false);
    }

    public int getRange(int phase) {
        if (phase >= 2) {
            return 4;
        }
        return 3;
    }

    @Override
    public double getDuration(int phase) {
        return 1.0;
    }

    /** Not used when a block is right in front of the boss */
    @Override
    public boolean canUse(BossEnemy boss, CollisionChecker col, Position playerPos) {
        return !line(boss.getPosition(), boss.getDirection(), 1, col).isEmpty();
    }

    @Override
    public BossAttack createAttack(BossEnemy boss, CollisionChecker col, Position playerPos) {
        int phase = boss.getCurrentPhase();
        return new AreaAttack(this, line(boss.getPosition(), boss.getDirection(), getRange(phase), col),
                getDuration(phase));
    }
}
