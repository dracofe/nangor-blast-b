package nangorblast.map;

import nangorblast.common.CollisionChecker;
import nangorblast.common.Position;
import nangorblast.map.block.IndestructibleBlock;

/**
 * Adapter exposing Person 2's {@link GameMap} through the shared {@link CollisionChecker} contract
 * required by Person 3's {@code AttackPattern}.
 */
public class MapCollisionChecker implements CollisionChecker {
    private final GameMap map;

    public MapCollisionChecker(GameMap map) {
        this.map = map;
    }

    @Override
    public int getWidth() {
        return map != null ? map.getWidth() : 0;
    }

    @Override
    public int getHeight() {
        return map != null ? map.getHeight() : 0;
    }

    @Override
    public boolean isInBounds(Position pos) {
        return map != null && map.isValidCoordinate(pos);
    }

    @Override
    public boolean isWalkable(Position pos) {
        return map != null && map.isWalkable(pos);
    }

    @Override
    public boolean blocksExplosion(Position pos) {
        return map == null || map.isExplosionBlocked(pos);
    }

    @Override
    public boolean isIndestructible(Position pos) {
        if (map == null || pos == null) {
            return true;
        }
        Tile tile = map.getTile(pos);
        if (tile == null) {
            return true;
        }
        return tile.getType() == TileType.INDESTRUCTIBLE_BLOCK
                || (tile.getBlock() instanceof IndestructibleBlock && tile.getBlock().isActive());
    }
}
