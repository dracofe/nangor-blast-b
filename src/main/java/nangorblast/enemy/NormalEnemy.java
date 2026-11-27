package nangorblast.enemy;

import nangorblast.common.Position;

/** A normal enemy: 1 health, 100 points, moves using a MovementBehavior (Patrol or Chase) */
public class NormalEnemy extends Enemy {
    public static final int HEALTH = 1;
    public static final int SCORE = 100;
    public static final double DEFAULT_SPEED = 2.0;

    private MovementBehavior behavior;

    /** Creates a normal enemy. speed is in tiles per second */
    public NormalEnemy(Position spawn, double speed, MovementBehavior behavior) {
        super(spawn, HEALTH, speed, SCORE);
        this.behavior = behavior;
    }

    /** Asks the behavior for the next tile once the move timer is ready, then tries to step there */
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
