package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class RemoteBomb extends Bomb {
    public RemoteBomb(Position position, Player owner) {
        super(position, BombType.REMOTE, owner, owner.getBlastRange());
    }

    @Override
    public boolean tick(double dt) {
        return false;
    }

    @Override
    public double getFuseTime() {
        return Double.POSITIVE_INFINITY;
    }
}
