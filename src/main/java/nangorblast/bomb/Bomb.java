package nangorblast.bomb;

import nangorblast.common.Entity;
import nangorblast.common.Position;
import nangorblast.player.Player;

public abstract class Bomb extends Entity {
    protected final BombType type;
    private final Player owner;
    private final int blastRange;

    protected Bomb(Position position, BombType type, Player owner, int blastRange) {
        super(position);
        this.type = type;
        this.owner = owner;
        this.blastRange = blastRange;
    }

    public abstract boolean tick(double dt);

    public abstract double getFuseTime();

    public BombType getType() {
        return type;
    }

    public Player getOwner() {
        return owner;
    }

    public int getBlastRange() {
        return blastRange;
    }
}
