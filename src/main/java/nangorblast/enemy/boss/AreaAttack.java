package nangorblast.enemy.boss;

import nangorblast.common.Position;

import java.util.HashSet;
import java.util.Set;

/** Attack that covers a fixed set of tiles */
public class AreaAttack extends BossAttack {
    private Set<Position> tiles;

    public AreaAttack(AttackPattern p, Set<Position> tiles, double duration) {
        super(p, duration);
        this.tiles = new HashSet<Position>(tiles);
    }

    @Override
    public Set<Position> getWarningTiles() {
        if (isWarning()) {
            return new HashSet<Position>(tiles);
        }
        return new HashSet<Position>();
    }

    @Override
    public Set<Position> getActiveTiles() {
        if (isActive()) {
            return new HashSet<Position>(tiles);
        }
        return new HashSet<Position>();
    }
}
