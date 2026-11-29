package nangorblast.support;

import nangorblast.input.KeySource;
import nangorblast.input.Keys;

import java.util.concurrent.ConcurrentLinkedQueue;

/** KeySource palsu: memutar urutan tombol yang sudah ditentukan, lalu TIMEOUT (atau EOF jika diminta). */
public class ScriptedKeySource implements KeySource {
    private final ConcurrentLinkedQueue<Integer> keys = new ConcurrentLinkedQueue<>();
    private final boolean eofAtEnd;
    public volatile boolean opened;
    public volatile boolean closed;

    public ScriptedKeySource(boolean eofAtEnd, int... script) {
        this.eofAtEnd = eofAtEnd;
        for (int k : script) {
            keys.add(k);
        }
    }

    @Override public void open() { opened = true; }

    @Override
    public int readKey(long timeoutMs) {
        Integer k = keys.poll();
        if (k != null) {
            return k;
        }
        if (eofAtEnd) {
            return Keys.EOF;
        }
        try {
            Thread.sleep(Math.min(timeoutMs, 5));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return Keys.TIMEOUT;
    }

    @Override public void close() { closed = true; }
}
