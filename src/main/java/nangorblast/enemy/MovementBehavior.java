package nangorblast.enemy;

import nangorblast.common.CollisionChecker;

import nangorblast.common.Position;

/** Decides where a normal enemy moves next */
public interface MovementBehavior {

    /** Returns the next tile, or null to stay */
    Position nextPosition(NormalEnemy self, CollisionChecker col, Position playerPos);
}
