package nangorblast.bomb;

import nangorblast.player.Player;

public class BombFactory {
    public Bomb create(BombType type, Player owner) {
        return switch (type) {
            case NORMAL -> new NormalBomb(owner.getPosition(), owner);
            case PUMPED -> new PumpedBomb(owner.getPosition(), owner);
            case REMOTE -> new RemoteBomb(owner.getPosition(), owner);
        };
    }
}
