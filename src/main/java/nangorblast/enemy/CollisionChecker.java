package nangorblast.enemy;

import nangorblast.common.Position;

/** Map questions that enemy movement and boss attacks need */
public interface CollisionChecker {

    /** Returns true if the position is inside the map */
    boolean isInside(Position pos);

    /** Returns true if an enemy may step onto this tile (no block, closed gate, bomb or other enemy) */
    boolean isWalkableForEnemy(Position pos);

    /** Returns true if a boss attack cannot pass this tile */
    boolean blocksAttack(Position pos);
}
