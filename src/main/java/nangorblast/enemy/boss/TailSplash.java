package nangorblast.enemy.boss;

import nangorblast.common.Position;
import nangorblast.common.CollisionChecker;

/** Hits the 8 tiles around the boss, makes the boss vulnerable */
public class TailSplash extends AttackPattern {

    public TailSplash() {
        super("Tail Splash", true);
    }

    @Override
    public double getDuration(int phase) {
        if (phase >= 2) {
            return 0.5;
        }
        return 1.0;
    }

    @Override
    public BossAttack createAttack(BossEnemy boss, CollisionChecker col, Position playerPos) {
        return new AreaAttack(this, around(boss.getPosition(), 1, col), getDuration(boss.getCurrentPhase()));
    }
}
