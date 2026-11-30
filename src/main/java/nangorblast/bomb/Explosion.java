package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.player.Player;

import java.util.List;

public class Explosion {
    public static final double DURATION_SEC = 0.5;
    private static final double EPSILON = 1e-9;

    private final Position position;
    private final BombType bombType;
    private final int blastRange;
    private final Player owner;
    private final List<Position> affectedTiles;
    private double duration = DURATION_SEC;
    private boolean active = true;

    public Explosion(Bomb bomb, List<Position> affectedTiles) {
        this.position = bomb.getPosition();
        this.bombType = bomb.getType();
        this.blastRange = bomb.getBlastRange();
        this.owner = bomb.getOwner();
        this.affectedTiles = List.copyOf(affectedTiles);
    }

    public void tick(double dt) {
        duration = Math.max(0, duration - dt);
        if (duration <= EPSILON) {
            active = false;
        }
    }

    public Position getPosition() {
        return position;
    }

    public BombType getBombType() {
        return bombType;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public Player getOwner() {
        return owner;
    }

    public double getDuration() {
        return duration;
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
