package nangorblast.map.block;

import nangorblast.bomb.BombType;
import nangorblast.common.Position;

/**
 * Indestructible Block (F04.2.1).
 * Cannot be destroyed by any explosion.
 * Blocks player and enemy movement, stops explosion spread, and cannot be occupied by a bomb.
 */
public class IndestructibleBlock extends Block {
    public static final char SYMBOL = '#';

    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(BombType bombType) {
        return false;
    }

    @Override
    public boolean isIndestructible() {
        return true;
    }

    @Override
    public boolean blocksMovement() {
        return true;
    }

    @Override
    public boolean blocksExplosion() {
        return true;
    }

    @Override
    public char getSymbol() {
        return SYMBOL;
    }

    @Override
    public boolean damage(BombType bombType) {
        return false;
    }

    @Override
    public String toString() {
        return "IndestructibleBlock" + position;
    }
}
