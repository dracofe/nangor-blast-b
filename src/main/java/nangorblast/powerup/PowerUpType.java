package nangorblast.powerup;

/**
 * Types of power-ups available in the game as defined in F06.
 */
public enum PowerUpType {
    BOMB_UP('+', "Bomb Up"),
    FIRE_UP('f', "Fire Up"),
    SPEED_UP('s', "Speed Up"),
    REMOTE_DETONATOR('r', "Remote Detonator"),
    HEART('h', "Heart");

    private final char symbol;
    private final String displayName;

    PowerUpType(char symbol, String displayName) {
        this.symbol = symbol;
        this.displayName = displayName;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static PowerUpType fromSymbol(char c) {
        for (PowerUpType type : values()) {
            if (type.symbol == c) {
                return type;
            }
        }
        return null;
    }
}
