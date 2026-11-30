package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public abstract class TimedBomb extends Bomb {
    private static final double EPSILON = 1e-9;

    private double fuseTime;

    protected TimedBomb(Position position, BombType type, Player owner, int blastRange, double fuseTime) {
        super(position, type, owner, blastRange);
        this.fuseTime = fuseTime;
    }

    @Override
    public boolean tick(double dt) {
        fuseTime = Math.max(0, fuseTime - dt);
        return fuseTime <= EPSILON;
    }

    @Override
    public double getFuseTime() {
        return fuseTime;
    }
}
