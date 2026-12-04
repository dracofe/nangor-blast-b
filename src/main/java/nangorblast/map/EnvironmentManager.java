package nangorblast.map;

import nangorblast.common.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages environmental mechanisms on the game map (F07.3).
 * Specifically handles Blue Resort mechanics (Water, Switch, Gate)
 * with deferred closing when occupied, as well as hooks for other map types.
 */
public class EnvironmentManager {
    private final List<Position> switchPositions;
    private final List<Tile> gateTiles;
    private GateState currentGlobalGateState;

    public EnvironmentManager() {
        this.switchPositions = new ArrayList<>();
        this.gateTiles = new ArrayList<>();
        this.currentGlobalGateState = GateState.CLOSED;
    }

    public void registerSwitch(Position pos) {
        if (pos != null && !switchPositions.contains(pos)) {
            switchPositions.add(pos);
        }
    }

    public void unregisterSwitch(Position pos) {
        if (pos != null) {
            switchPositions.remove(pos);
        }
    }

    public void registerGate(Tile gateTile) {
        if (gateTile != null && !gateTiles.contains(gateTile)) {
            gateTiles.add(gateTile);
            gateTile.setGateState(currentGlobalGateState);
        }
    }

    public void unregisterGate(Position pos) {
        if (pos != null) {
            gateTiles.removeIf(tile -> pos.equals(tile.getPosition()));
        }
    }

    public List<Position> getSwitchPositions() {
        return Collections.unmodifiableList(switchPositions);
    }

    public List<Tile> getGateTiles() {
        return Collections.unmodifiableList(gateTiles);
    }

    public GateState getGlobalGateState() {
        return currentGlobalGateState;
    }

    /**
     * Checks if a given position contains a Switch.
     */
    public boolean isSwitch(Position pos) {
        return pos != null && switchPositions.contains(pos);
    }

    /**
     * Called when the player steps onto a tile.
     * If the tile is a Switch, toggles the state of all gates (F07.3.2).
     * @return true if a switch was activated.
     */
    public boolean onPlayerStep(Position playerPos) {
        if (isSwitch(playerPos)) {
            toggleGates();
            return true;
        }
        return false;
    }

    /**
     * Toggles the global gate state (OPEN <-> CLOSED).
     * If closing: gates that are currently occupied wait until empty before fully closing (F07.3 rule 5).
     */
    public void toggleGates() {
        GateState targetState = currentGlobalGateState.toggle();
        setGlobalGateState(targetState);
    }

    /**
     * Sets the global gate state directly.
     */
    public void setGlobalGateState(GateState targetState) {
        this.currentGlobalGateState = targetState;

        for (Tile gateTile : gateTiles) {
            if (targetState == GateState.OPEN) {
                gateTile.setGateState(GateState.OPEN);
                gateTile.setPendingClose(false);
            } else {
                // If the gate is occupied by an entity, postpone closing (F07.3 rule 5)
                if (gateTile.isOccupied()) {
                    gateTile.setPendingClose(true);
                } else {
                    gateTile.setGateState(GateState.CLOSED);
                    gateTile.setPendingClose(false);
                }
            }
        }
    }

    /**
     * Periodic update to handle deferred gate closing and environmental cycles.
     */
    public void update() {
        // Resolve pending gate closures
        for (Tile gateTile : gateTiles) {
            if (gateTile.isPendingClose() && !gateTile.isOccupied()) {
                gateTile.setGateState(GateState.CLOSED);
                gateTile.setPendingClose(false);
            }
        }
    }

    /**
     * Calculates movement speed modifier for an entity at the given tile.
     * Water Tile slows movement by 50% (multiplier 0.5) per F07.3.2.
     */
    public double getSpeedModifier(Tile tile) {
        if (tile == null) {
            return 1.0;
        }
        return tile.getSpeedModifier();
    }

    /**
     * Resets environment mechanism to initial game state.
     */
    public void reset() {
        this.currentGlobalGateState = GateState.CLOSED;
        for (Tile gateTile : gateTiles) {
            gateTile.setGateState(GateState.CLOSED);
            gateTile.setPendingClose(false);
        }
    }
}
