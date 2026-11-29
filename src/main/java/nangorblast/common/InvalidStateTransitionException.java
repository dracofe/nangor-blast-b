package nangorblast.common;

/** Perpindahan GameState yang tidak diizinkan (mis. MENU -> PAUSED). */
public class InvalidStateTransitionException extends GameException {
    private static final long serialVersionUID = 1L;

    private final Enum<?> from;
    private final Enum<?> to;

    public InvalidStateTransitionException(Enum<?> from, Enum<?> to) {
        super("Transisi state tidak valid: " + from + " -> " + to);
        this.from = from;
        this.to = to;
    }

    public Enum<?> getFrom() {
        return from;
    }

    public Enum<?> getTo() {
        return to;
    }
}
