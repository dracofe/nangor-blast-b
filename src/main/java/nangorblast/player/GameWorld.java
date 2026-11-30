package nangorblast.player;

import nangorblast.common.Direction;
import nangorblast.common.Position;

public interface GameWorld {
    boolean isInBounds(Position position);

    boolean isWalkable(Position position);

    default Position applyTileEffect(Position target, Direction moving) {
        return target;
    }

    default double speedModifier(Position position) {
        return 1.0;
    }

    default void onPlayerMoved(Position from, Position to) {
    }

    default void onPlayerRespawned(Position from, Position to) {
    }
}
