package nangorblast.map;

/**
 * Types of tiles supported by the map system as defined in F07.2.
 */
public enum TileType {
    WALKABLE('.', "Walkable Space"),
    INDESTRUCTIBLE_BLOCK('#', "Indestructible Block"),
    DESTRUCTIBLE_BLOCK('D', "Destructible Block"),
    REINFORCED_BLOCK('R', "Reinforced Block"),
    WATER('W', "Water Tile"),
    SWITCH('S', "Switch"),
    GATE_CLOSED('G', "Gate (Closed)"),
    GATE_OPEN('g', "Gate (Open)"),
    LAVA('H', "Lava Tile"),
    ICE('I', "Ice Tile"),
    LASER('L', "Laser Trap"),
    EXIT('X', "Exit");

    private final char symbol;
    private final String description;

    TileType(char symbol, String description) {
        this.symbol = symbol;
        this.description = description;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getDescription() {
        return description;
    }

    public static TileType fromSymbol(char c) {
        for (TileType type : values()) {
            if (type.symbol == c) {
                return type;
            }
        }
        return null;
    }
}
