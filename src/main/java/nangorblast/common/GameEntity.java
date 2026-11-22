package nangorblast.common;

/**
 * Base abstract class for all entities on the game map.
 */
public abstract class GameEntity {
    protected Position position;
    protected boolean active;

    public GameEntity(Position position) {
        this.position = position;
        this.active = true;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
