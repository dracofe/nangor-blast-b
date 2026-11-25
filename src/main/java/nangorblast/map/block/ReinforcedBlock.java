package nangorblast.map.block;

import nangorblast.bomb.BombType;
import nangorblast.common.Position;

/**
 * Reinforced Block (F04.2.3).
 * Can ONLY be destroyed using Pumped Bomb (Normal Bomb and Remote Bomb do not affect it).
 * Halts explosion propagation on its tile until destroyed.
 * When destroyed, its tile becomes walkable.
 * Featured in Green Garden (MAP TYPE A).
 */
public class ReinforcedBlock extends Block {
    public static final char SYMBOL = 'R';

    public ReinforcedBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(BombType bombType) {
        return bombType == BombType.PUMPED;
    }

    @Override
    public boolean isIndestructible() {
        return false;
    }

    @Override
    public boolean blocksMovement() {
        return isActive();
    }

    @Override
    public boolean blocksExplosion() {
        return isActive();
    }

    @Override
    public char getSymbol() {
        return SYMBOL;
    }

    @Override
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

    @Override
    public String toString() {
        return "ReinforcedBlock" + position;
    }
}
