package nangorblast.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pengelola concurrency: thread pool untuk bagian paralel Game Process (F09.3).
 * Lock bersama TIDAK dimiliki di sini: tiap sesi punya satu ReentrantLock di GameContext.getLock()
 * (dibuat GameInitializer). Satu lock per sesi berarti tidak mungkin ada deadlock akibat urutan kunci.
 */
public class ConcurrencyManager {
    private final ExecutorService executor;
    private final long taskTimeoutMs;

    public ConcurrencyManager() {
        this(3, 2000);
    }

    public ConcurrencyManager(int workers, long taskTimeoutMs) {
        AtomicInteger counter = new AtomicInteger();
        this.executor = Executors.newFixedThreadPool(workers, r -> {
            Thread t = new Thread(r, "nb-worker-" + counter.incrementAndGet());
            t.setDaemon(true);
            return t;
        });
        this.taskTimeoutMs = taskTimeoutMs;
    }

    public void runAsync(Runnable task) {
        executor.execute(task);
    }

    /**
     * Menjalankan semua task secara paralel lalu menunggu semuanya selesai (barrier).
     * Error pada task diteruskan; task yang melebihi batas waktu dibatalkan dan dilaporkan.
     */
    public void runAllAndWait(List<? extends Runnable> tasks) {
        if (tasks.isEmpty()) {
            return;
        }
        List<Callable<Void>> calls = new ArrayList<>();
        for (Runnable task : tasks) {
            calls.add(() -> {
                task.run();
                return null;
            });
        }
        List<Future<Void>> futures;
        try {
            futures = executor.invokeAll(calls, taskTimeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Menunggu task paralel terinterupsi", e);
        }
        for (Future<Void> future : futures) {
            if (future.isCancelled()) {
                throw new IllegalStateException("Task paralel melebihi batas waktu " + taskTimeoutMs + " ms");
            }
            try {
                future.get();
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException re) {
                    throw re;
                }
                throw new IllegalStateException(cause);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Menunggu task paralel terinterupsi", e);
            }
        }
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public boolean isShutdown() {
        return executor.isShutdown();
    }
}
