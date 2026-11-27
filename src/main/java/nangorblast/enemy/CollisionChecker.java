package nangorblast.enemy;

import nangorblast.common.Position;

/** Map checks for enemy movement and boss attacks */
public interface CollisionChecker {

    boolean isInside(Position pos);

    boolean isWalkableForEnemy(Position pos);

    boolean blocksAttack(Position pos);
}
