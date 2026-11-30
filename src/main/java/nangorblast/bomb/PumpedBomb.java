package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class PumpedBomb extends TimedBomb {
    public static final double FUSE_SEC = 4.5;
    public static final int EXTRA_RANGE = 2;
    public static final int MAX_RANGE = 7;

    public PumpedBomb(Position position, Player owner) {
        super(position, BombType.PUMPED, owner,
                Math.min(MAX_RANGE, owner.getBlastRange() + EXTRA_RANGE), FUSE_SEC);
    }
}
