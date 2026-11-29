package nangorblast.engine;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameLoopTest {
    @Test
    void ticksRepeatedlyWithBoundedPositiveDelta() throws Exception {
        CopyOnWriteArrayList<Double> deltas = new CopyOnWriteArrayList<>();
        GameLoop loop = new GameLoop(10, deltas::add);
        loop.start();
        Thread.sleep(300);
        loop.stop();
        int n = deltas.size();
        assertTrue(n >= 8 && n <= 40, "jumlah tick wajar, was " + n);
        for (double d : deltas) {
            assertTrue(d > 0 && d <= GameLoop.MAX_DELTA_SECONDS, "delta " + d);
        }
        Thread.sleep(60);
        assertEquals(n, deltas.size(), "tidak ada tick setelah stop");
        assertFalse(loop.isRunning());
    }

    @Test
    void survivesTickExceptions() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        GameLoop loop = new GameLoop(5, dt -> {
            if (calls.incrementAndGet() == 1) {
                throw new IllegalStateException("sengaja");
            }
        });
        loop.start();
        Thread.sleep(100);
        loop.stop();
        assertTrue(calls.get() > 3, "loop tetap berjalan setelah error");
    }

    @Test
    void stopsItselfAndReportsFatalAfterRepeatedFailures() throws Exception {
        CountDownLatch fatal = new CountDownLatch(1);
        GameLoop loop = new GameLoop(1, dt -> {
            throw new IllegalStateException("selalu gagal");
        }, fatal::countDown);
        loop.start();
        assertTrue(fatal.await(3, TimeUnit.SECONDS));
        loop.stop();
        assertFalse(loop.isRunning());
    }

    @Test
    void cannotStartTwice() {
        GameLoop loop = new GameLoop(10, dt -> { });
        loop.start();
        try {
            assertThrows(IllegalStateException.class, loop::start);
        } finally {
            loop.stop();
        }
    }

    @Test
    void rejectsNonPositiveRate() {
        assertThrows(IllegalArgumentException.class, () -> new GameLoop(0, dt -> { }));
    }
}
