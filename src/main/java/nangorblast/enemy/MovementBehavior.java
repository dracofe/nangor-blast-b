package nangorblast.enemy;

import nangorblast.common.Position;

/** Strategy that decides where a normal enemy walks next */
public interface MovementBehavior {

    /** Returns the adjacent tile to step onto, or null to stay. playerPos may be null */
    Position nextPosition(NormalEnemy self, CollisionChecker col, Position playerPos);
}
