package nangorblast.engine;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConcurrencyManagerTest {
    @Test
    void runsTasksTrulyInParallel() {
        ConcurrencyManager cm = new ConcurrencyManager();
        CountDownLatch together = new CountDownLatch(3);
        Set<String> threads = ConcurrentHashMap.newKeySet();
        Runnable task = () -> {
            threads.add(Thread.currentThread().getName());
            together.countDown();
            try {
                // hanya lolos jika ketiga task berjalan BERSAMAAN
                if (!together.await(1, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("tidak paralel");
                }
            } catch (InterruptedException e) {
                throw new IllegalStateException(e);
            }
        };
        try {
            cm.runAllAndWait(List.of(task, task, task));
            assertEquals(3, threads.size());
            threads.forEach(n -> assertTrue(n.startsWith("nb-worker-"), n));
        } finally {
            cm.shutdown();
        }
    }

    @Test
    void waitsForAllTasksBeforeReturning() {
        ConcurrencyManager cm = new ConcurrencyManager();
        int[] done = new int[1];
        Runnable slow = () -> {
            try {
                Thread.sleep(80);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            synchronized (done) {
                done[0]++;
            }
        };
        try {
            cm.runAllAndWait(List.of(slow, slow, slow));
            assertEquals(3, done[0]);
        } finally {
            cm.shutdown();
        }
    }

    @Test
    void propagatesTaskFailure() {
        ConcurrencyManager cm = new ConcurrencyManager();
        try {
            assertThrows(IllegalArgumentException.class, () -> cm.runAllAndWait(List.of(
                    () -> { },
                    () -> { throw new IllegalArgumentException("gagal"); })));
        } finally {
            cm.shutdown();
        }
    }

    @Test
    void cancelsAndReportsTaskThatExceedsTimeout() {
        ConcurrencyManager cm = new ConcurrencyManager(2, 100);
        try {
            assertThrows(IllegalStateException.class, () -> cm.runAllAndWait(List.of(() -> {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            })));
        } finally {
            cm.shutdown();
        }
    }

    @Test
    void shutdownStopsPool() {
        ConcurrencyManager cm = new ConcurrencyManager();
        assertFalse(cm.isShutdown());
        cm.shutdown();
        assertTrue(cm.isShutdown());
    }
}
