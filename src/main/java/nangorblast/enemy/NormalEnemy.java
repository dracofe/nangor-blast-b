package nangorblast.enemy;

import nangorblast.common.CollisionChecker;

import nangorblast.common.Position;

/** Normal enemy that moves using a MovementBehavior */
public class NormalEnemy extends Enemy {
    public static final int HEALTH = 1;
    public static final int SCORE = 100;
    public static final double DEFAULT_SPEED = 2.0;

    private MovementBehavior behavior;

    public NormalEnemy(Position spawn, double speed, MovementBehavior behavior) {
        super(spawn, HEALTH, speed, SCORE);
        this.behavior = behavior;
    }

    @Override
    public void act(double dt, CollisionChecker col, Position playerPos) {
        if (!isActive() || behavior == null) {
            return;
        }
        if (!readyToMove(dt)) {
            return;
        }
        Position next = behavior.nextPosition(this, col, playerPos);
        tryMove(next, col);
    }

    @Override
    public char getSymbol() {
        return 'E';
    }

    public MovementBehavior getBehavior() {
        return behavior;
    }
}
