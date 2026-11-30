package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

public class NormalBomb extends TimedBomb {
    public static final double FUSE_SEC = 3.0;

    public NormalBomb(Position position, Player owner) {
        super(position, BombType.NORMAL, owner, owner.getBlastRange(), FUSE_SEC);
    }
}
