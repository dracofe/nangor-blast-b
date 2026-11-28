package nangorblast.common;

/**
 * Shared collision query interface used by Enemy / Boss attack patterns (Person 3).
 */
public interface CollisionChecker {
    int getWidth();

    int getHeight();

    boolean isInBounds(Position pos);

    boolean isWalkable(Position pos);

    boolean blocksExplosion(Position pos);

    boolean isIndestructible(Position pos);
}
