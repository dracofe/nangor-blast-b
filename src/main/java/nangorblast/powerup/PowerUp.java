package nangorblast.powerup;

import nangorblast.common.GameEntity;
import nangorblast.common.Position;

/**
 * Represents a Power-Up item on the map.
 */
public class PowerUp extends GameEntity {
    private final PowerUpType type;

    public PowerUp(Position position, PowerUpType type) {
        super(position);
        this.type = type;
    }

    public PowerUpType getType() {
        return type;
    }

    public char getSymbol() {
        return type != null ? type.getSymbol() : '?';
    }

    @Override
    public String toString() {
        return "PowerUp{" + "type=" + type + ", position=" + position + ", active=" + active + '}';
    }
}
