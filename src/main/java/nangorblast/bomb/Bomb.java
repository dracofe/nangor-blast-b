package nangorblast.bomb;

import nangorblast.common.Entity;
import nangorblast.common.Position;

/** STUB (owner: Person 1). Placed bomb on the map. Replace with the real implementation. */
public abstract class Bomb extends Entity {
    protected BombType type;

    public Bomb(Position position, BombType type) {
        super(position);
        this.type = type;
    }

    public BombType getType() {
        return type;
    }
}
