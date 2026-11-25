package nangorblast.map;

import nangorblast.common.Position;
import nangorblast.map.block.Block;
import nangorblast.powerup.PowerUp;

/**
 * Represents a single coordinate grid tile on the map (F07).
 * Encapsulates terrain type, blocks, power-ups, occupancy, and environmental properties.
 */
public class Tile {
    private final Position position;
    private TileType type;
    private Block block;
    private PowerUp powerUp;
    private GateState gateState;
    private boolean pendingClose;

    // Entity occupancy tracking
    private boolean hasPlayer;
    private boolean hasEnemy;
    private boolean hasBomb;

    public Tile(Position position, TileType type) {
        this.position = position;
        this.type = type != null ? type : TileType.WALKABLE;
        if (this.type == TileType.GATE_CLOSED) {
            this.gateState = GateState.CLOSED;
        } else if (this.type == TileType.GATE_OPEN) {
            this.gateState = GateState.OPEN;
        } else {
            this.gateState = null;
        }
        this.pendingClose = false;
    }

    public Position getPosition() {
        return position;
    }

    public TileType getType() {
        return type;
    }

    public void setType(TileType type) {
        this.type = type;
        if (type == TileType.GATE_CLOSED) {
            this.gateState = GateState.CLOSED;
        } else if (type == TileType.GATE_OPEN) {
            this.gateState = GateState.OPEN;
        }
    }

    public Block getBlock() {
        return block;
    }

    public void setBlock(Block block) {
        this.block = block;
    }

    public boolean hasBlock() {
        return block != null && block.isActive();
    }

    public PowerUp getPowerUp() {
        return powerUp;
    }

    public void setPowerUp(PowerUp powerUp) {
        this.powerUp = powerUp;
    }

    public boolean hasPowerUp() {
        return powerUp != null && powerUp.isActive();
    }

    public boolean isGate() {
        return type == TileType.GATE_CLOSED || type == TileType.GATE_OPEN || gateState != null;
    }

    public GateState getGateState() {
        return gateState;
    }

    public void setGateState(GateState gateState) {
        this.gateState = gateState;
        if (gateState == GateState.OPEN) {
            this.type = TileType.GATE_OPEN;
            this.pendingClose = false;
        } else if (gateState == GateState.CLOSED) {
            this.type = TileType.GATE_CLOSED;
        }
    }

    public boolean isPendingClose() {
        return pendingClose;
    }

    public void setPendingClose(boolean pendingClose) {
        this.pendingClose = pendingClose;
    }

    public boolean hasPlayer() {
        return hasPlayer;
    }

    public void setHasPlayer(boolean hasPlayer) {
        this.hasPlayer = hasPlayer;
    }

    public boolean hasEnemy() {
        return hasEnemy;
    }

    public void setHasEnemy(boolean hasEnemy) {
        this.hasEnemy = hasEnemy;
    }

    public boolean hasBomb() {
        return hasBomb;
    }

    public void setHasBomb(boolean hasBomb) {
        this.hasBomb = hasBomb;
    }

    /**
     * Checks if this tile is currently occupied by player, enemy, or bomb.
     */
    public boolean isOccupied() {
        return hasPlayer || hasEnemy || hasBomb;
    }

    /**
     * Checks whether this tile can be traversed by an entity (F01.2.1, F07.3).
     */
    public boolean isWalkable() {
        if (hasBlock()) {
            return false;
        }
        if (type == TileType.INDESTRUCTIBLE_BLOCK) {
            return false;
        }
        if (isGate() && gateState == GateState.CLOSED) {
            return false;
        }
        return true;
    }

    /**
     * Checks whether this tile halts explosion propagation (F03.2, F04, F07.3).
     */
    public boolean blocksExplosion() {
        if (hasBlock()) {
            return true;
        }
        if (type == TileType.INDESTRUCTIBLE_BLOCK) {
            return true;
        }
        if (isGate() && gateState == GateState.CLOSED) {
            return true;
        }
        // Water and Ice tiles do not block explosion (F03.2.13)
        return false;
    }

    /**
     * Movement speed multiplier on this tile.
     * Water Tile reduces player speed by 50% (multiplier 0.5) per F07.3.2.
     */
    public double getSpeedModifier() {
        if (type == TileType.WATER) {
            return 0.5;
        }
        return 1.0;
    }

    /**
     * Returns the visual symbol of this tile according to F07.2.
     */
    public char getSymbol() {
        if (hasBlock()) {
            return block.getSymbol();
        }
        if (hasPowerUp()) {
            return powerUp.getSymbol();
        }
        if (isGate()) {
            return gateState == GateState.OPEN ? 'g' : 'G';
        }
        return type.getSymbol();
    }

    @Override
    public String toString() {
        return "Tile{" + position + ", type=" + type + ", walkable=" + isWalkable() + "}";
    }
}
