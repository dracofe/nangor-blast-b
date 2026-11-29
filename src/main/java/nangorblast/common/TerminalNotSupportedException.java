package nangorblast.common;

/** Terminal tidak mendukung mode input real-time (raw mode). */
public class TerminalNotSupportedException extends GameException {
    private static final long serialVersionUID = 1L;

    public TerminalNotSupportedException(String message) {
        super(message);
    }

    public TerminalNotSupportedException(String message, Throwable cause) {
        super(message, cause);
    }
}
