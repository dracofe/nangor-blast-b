package nangorblast.map;

/**
 * State of a Gate mechanism (OPEN or CLOSED).
 */
public enum GateState {
    OPEN,
    CLOSED;

    public GateState toggle() {
        return this == OPEN ? CLOSED : OPEN;
    }
}
