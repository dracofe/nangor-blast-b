package nangorblast.engine;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.concurrent.locks.LockSupport;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Game loop real-time di thread sendiri ("game-loop"). Tick dijaga mendekati tickRateMs;
 * delta waktu nyata dikirim ke listener (dibatasi 0,25 dtk agar tidak melompat setelah lag).
 */
public class GameLoop implements Runnable {
    private static final Logger LOG = Logger.getLogger(GameLoop.class.getName());
    static final double MAX_DELTA_SECONDS = 0.25;
    private static final int MAX_CONSECUTIVE_FAILURES = 10;

    private final long tickNanos;
    private final TickListener onTick;
    private final Runnable onFatal;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile Thread thread;

    public GameLoop(int tickRateMs, TickListener onTick) {
        this(tickRateMs, onTick, () -> { });
    }

    public GameLoop(int tickRateMs, TickListener onTick, Runnable onFatal) {
        if (tickRateMs <= 0) {
            throw new IllegalArgumentException("tickRateMs harus > 0");
        }
        this.tickNanos = tickRateMs * 1_000_000L;
        this.onTick = onTick;
        this.onFatal = onFatal;
    }

    public synchronized void start() {
        if (running.get()) {
            throw new IllegalStateException("GameLoop sudah berjalan");
        }
        running.set(true);
        Thread t = new Thread(this, "game-loop");
        t.setDaemon(true);
        thread = t;
        t.start();
    }

    @Override
    public void run() {
        long previous = System.nanoTime();
        long next = previous + tickNanos;
        int failures = 0;
        boolean fatal = false;
        while (running.get()) {
            long now = System.nanoTime();
            double dt = Math.min((now - previous) / 1_000_000_000.0, MAX_DELTA_SECONDS);
            previous = now;
            try {
                onTick.onTick(dt);
                failures = 0;
            } catch (RuntimeException e) {
                LOG.log(Level.SEVERE, "Error pada tick game loop", e);
                if (++failures >= MAX_CONSECUTIVE_FAILURES) {
                    LOG.severe("Terlalu banyak error beruntun, game loop dihentikan");
                    fatal = true;
                    break;
                }
            }
            long sleep = next - System.nanoTime();
            if (sleep > 0) {
                LockSupport.parkNanos(sleep);
            } else {
                next = System.nanoTime(); // tertinggal: sinkron ulang, jangan mengejar tick
            }
            next += tickNanos;
        }
        running.set(false);
        if (fatal) {
            onFatal.run();
        }
    }

    /** Menghentikan loop dan menunggu thread selesai (maks 1 dtk). Aman dipanggil dari thread loop sendiri. */
    public void stop() {
        running.set(false);
        Thread t = thread;
        if (t != null && t != Thread.currentThread()) {
            LockSupport.unpark(t);
            try {
                t.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public boolean isRunning() {
        return running.get();
    }
}
