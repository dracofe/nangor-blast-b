package game;

/**
 * Kontrak antara Player dan map/game engine.
 * Player tidak perlu tahu detail Block, Enemy, Bomb, Gate; cukup bertanya ke world.
 */
public interface GameWorld {

    /** Apakah posisi berada di dalam batas map. */
    boolean isInBounds(Position p);

    /**
     * Apakah tile bisa ditempati player: bukan block, enemy, bomb aktif,
     * Gate tertutup, entitas/objek lain, dan berada di dalam map.
     */
    boolean isWalkable(Position p);

    /**
     * Hook efek tile khusus pada tujuan gerak (mis. Ice Tile / White Glacier, F07.3.4).
     * Default: tidak ada efek, tujuan tetap.
     */
    default Position applyTileEffect(Position target, Direction moving) {
        return target;
    }
}
