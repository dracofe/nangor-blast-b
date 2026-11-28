package nangorblast.common;

import nangorblast.bomb.BombType;
import nangorblast.powerup.PowerUpType;

/**
 * Adapter utilities reconciling Person 1's naming/variants in the integrated UML
 * ({@code bomType}, {@code direction}, {@code PowerUptype}) with Person 2's canonical types
 * ({@link BombType}, {@link Direction}, {@link PowerUpType}) without altering Person 2's classes.
 */
public final class TypeAdapters {

    private TypeAdapters() {
    }

    /**
     * Converts Person 1's {@code bomType} string ("Normal", "Pumped", "Remote") to {@link BombType}.
     */
    public static BombType parseBombType(String rawName) {
        if (rawName == null) {
            return BombType.NORMAL;
        }
        return switch (rawName.trim().toUpperCase()) {
            case "NORMAL" -> BombType.NORMAL;
            case "PUMPED" -> BombType.PUMPED;
            case "REMOTE" -> BombType.REMOTE;
            default -> throw new IllegalArgumentException("Unknown bomb type: " + rawName);
        };
    }

    /**
     * Converts a direction name ("Up", "Down", "Left", "Right", or "None") to {@link Direction},
     * returning {@code null} for "None" since Person 2's {@link Direction} models only cardinal steps.
     */
    public static Direction parseDirection(String rawDirection) {
        if (rawDirection == null) {
            return null;
        }
        return switch (rawDirection.trim().toUpperCase()) {
            case "UP" -> Direction.UP;
            case "DOWN" -> Direction.DOWN;
            case "LEFT" -> Direction.LEFT;
            case "RIGHT" -> Direction.RIGHT;
            case "NONE" -> null;
            default -> throw new IllegalArgumentException("Unknown direction: " + rawDirection);
        };
    }

    /**
     * Moves a position one step in {@code dir}, returning {@code pos} unchanged when {@code dir == null} (NONE).
     */
    public static Position moveOrStay(Position pos, Direction dir) {
        if (pos == null || dir == null) {
            return pos;
        }
        return pos.move(dir);
    }

    /**
     * Converts Person 1's {@code PowerUptype} name ("Bomb_up", "Fire_up", etc.) to {@link PowerUpType}.
     */
    public static PowerUpType parsePowerUpType(String rawType) {
        if (rawType == null) {
            return null;
        }
        return switch (rawType.trim().toUpperCase()) {
            case "BOMB_UP" -> PowerUpType.BOMB_UP;
            case "FIRE_UP" -> PowerUpType.FIRE_UP;
            case "SPEED_UP" -> PowerUpType.SPEED_UP;
            case "REMOTE_DETONATOR" -> PowerUpType.REMOTE_DETONATOR;
            case "HEART" -> PowerUpType.HEART;
            default -> throw new IllegalArgumentException("Unknown power-up type: " + rawType);
        };
    }
}
