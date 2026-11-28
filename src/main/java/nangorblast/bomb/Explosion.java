package nangorblast.bomb;

import nangorblast.common.Position;

import java.util.ArrayList;
import java.util.List;

/** STUB (owner: Person 1). Tiles hit by one bomb blast. Replace with the real implementation. */
public class Explosion {
    private final BombType bombType;
    private final List<Position> affectedTiles;
    private boolean active = true;

    public Explosion(BombType bombType, List<Position> affectedTiles) {
        this.bombType = bombType;
        this.affectedTiles = affectedTiles != null ? affectedTiles : new ArrayList<Position>();
    }

    public BombType getBombType() {
        return bombType;
    }

    public List<Position> getAffectedTiles() {
        return affectedTiles;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
