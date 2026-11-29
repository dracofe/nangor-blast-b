package nangorblast.input;

import nangorblast.common.TerminalNotSupportedException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Raw mode tanpa library lewat perintah stty (Linux/macOS). Windows memakai {@link JLineKeySource}.
 * Pengaturan terminal dikembalikan di close() dan lewat shutdown hook agar terminal tidak "rusak".
 */
public class StdinKeySource extends AbstractKeySource {
    private String savedSettings;
    private boolean opened;
    private Thread restoreHook;

    @Override
    public void open() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            throw new TerminalNotSupportedException("StdinKeySource tidak mendukung Windows; gunakan JLineKeySource");
        }
        try {
            savedSettings = run("stty -g < /dev/tty").trim();
            run("stty -icanon -echo min 1 time 0 < /dev/tty");
        } catch (IOException e) {
            throw new TerminalNotSupportedException(
                    "Terminal interaktif tidak ditemukan. Jalankan di terminal, bukan lewat pipe/IDE console.", e);
        }
        opened = true;
        restoreHook = new Thread(this::restore, "terminal-restore");
        Runtime.getRuntime().addShutdownHook(restoreHook);
    }

    @Override
    protected int readRaw(long timeoutMs) throws IOException {
        InputStream in = System.in;
        long deadline = System.nanoTime() + timeoutMs * 1_000_000L;
        while (true) {
            if (in.available() > 0) {
                int b = in.read();
                if (b < 0) {
                    return Keys.EOF;
                }
                if (b >= 128) {
                    continue; // abaikan byte non-ASCII
                }
                return b;
            }
            if (System.nanoTime() >= deadline) {
                return Keys.TIMEOUT;
            }
            try {
                Thread.sleep(5);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return Keys.TIMEOUT;
            }
        }
    }

    @Override
    public void close() {
        restore();
        if (restoreHook != null) {
            try {
                Runtime.getRuntime().removeShutdownHook(restoreHook);
            } catch (IllegalStateException ignored) {
                // JVM sedang shutdown: hook akan berjalan sendiri
            }
            restoreHook = null;
        }
    }

    private synchronized void restore() {
        if (!opened) {
            return;
        }
        opened = false;
        try {
            run("stty " + savedSettings + " < /dev/tty");
        } catch (IOException ignored) {
            // upaya terakhir; tidak ada yang bisa dilakukan lagi
        }
    }

    private static String run(String command) throws IOException {
        Process p = new ProcessBuilder("sh", "-c", command).redirectErrorStream(true).start();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        p.getInputStream().transferTo(out);
        try {
            if (p.waitFor() != 0) {
                throw new IOException("Perintah gagal: " + command + " -> " + out);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Terinterupsi", e);
        }
        return out.toString();
    }
}
