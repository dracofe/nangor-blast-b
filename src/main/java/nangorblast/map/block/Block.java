package nangorblast.map.block;

import nangorblast.bomb.BombType;
import nangorblast.common.GameEntity;
import nangorblast.common.Position;

/**
 * Base abstract class for blocks on the game map (F04).
 * Blocks obstruct entity movement and explosion propagation.
 */
public abstract class Block extends GameEntity {

    protected Block(Position position) {
        super(position);
    }

    /**
     * Determines whether this block can be destroyed by an explosion of the given bomb type.
     * If bombType is null, defaults to normal explosion check.
     */
    public abstract boolean canBeDestroyedBy(BombType bombType);

    /**
     * Whether this block is completely indestructible.
     */
    public abstract boolean isIndestructible();

    /**
     * Whether this block currently blocks entity movement.
     */
    public abstract boolean blocksMovement();

    /**
     * Whether this block currently blocks explosion propagation.
     */
    public abstract boolean blocksExplosion();

    /**
     * Character symbol representing this block.
     */
    public abstract char getSymbol();

    /**
     * Inflicts damage onto this block with the given bomb type explosion.
     * @return true if the block was successfully destroyed by this damage.
     */
    public boolean damage(BombType bombType) {
        if (!isActive()) {
            return false;
        }
        if (canBeDestroyedBy(bombType)) {
            setActive(false);
            return true;
        }
        return false;
    }

    /**
     * Destroys this block if it is destructible.
     */
    public boolean destroy() {
        return damage(BombType.NORMAL);
    }
}
