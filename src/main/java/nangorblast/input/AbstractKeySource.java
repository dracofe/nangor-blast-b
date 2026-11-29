package nangorblast.input;

import java.io.IOException;

/**
 * Template Method: subclass hanya menyediakan {@link #readRaw}; penerjemahan escape sequence
 * tombol panah (ESC [ A/B/C/D) ditangani di sini sehingga sama untuk semua sumber.
 */
public abstract class AbstractKeySource implements KeySource {
    private static final long ESC_WAIT_MS = 25;

    /** Membaca satu byte/char mentah, atau Keys.TIMEOUT / Keys.EOF. */
    protected abstract int readRaw(long timeoutMs) throws IOException;

    @Override
    public final int readKey(long timeoutMs) throws IOException {
        int c = readRaw(timeoutMs);
        if (c != Keys.ESC) {
            return c;
        }
        int second = readRaw(ESC_WAIT_MS);
        if (second == Keys.TIMEOUT) {
            return Keys.ESC; // ESC berdiri sendiri
        }
        if (second != '[' && second != 'O') {
            return Keys.UNKNOWN_SEQUENCE;
        }
        int c3 = readRaw(ESC_WAIT_MS);
        // lewati parameter (mis. ESC [ 1 ; 5 A) sampai byte akhir
        while (c3 >= 0x20 && c3 <= 0x3F) {
            c3 = readRaw(ESC_WAIT_MS);
        }
        return switch (c3) {
            case 'A' -> Keys.UP;
            case 'B' -> Keys.DOWN;
            case 'C' -> Keys.RIGHT;
            case 'D' -> Keys.LEFT;
            default -> Keys.UNKNOWN_SEQUENCE;
        };
    }
}
