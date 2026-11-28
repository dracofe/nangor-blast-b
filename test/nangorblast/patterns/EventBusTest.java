package nangorblast.patterns;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class EventBusTest {

    @Test
    void deliversOnlyToMatchingType() {
        EventBus bus = new EventBus();
        List<String> strings = new ArrayList<>();
        List<Integer> ints = new ArrayList<>();
        bus.subscribe(String.class, strings::add);
        bus.subscribe(Integer.class, ints::add);

        assertEquals(1, bus.publish("halo"));
        assertEquals(List.of("halo"), strings);
        assertTrue(ints.isEmpty());
    }

    @Test
    void unsubscribeStopsDelivery() {
        EventBus bus = new EventBus();
        List<String> got = new ArrayList<>();
        Consumer<String> listener = got::add;
        bus.subscribe(String.class, listener);

        assertTrue(bus.unsubscribe(String.class, listener));
        assertEquals(0, bus.publish("x"));
        assertTrue(got.isEmpty());
    }

    @Test
    void failingListenerDoesNotBlockOthers() {
        EventBus bus = new EventBus();
        List<String> got = new ArrayList<>();
        bus.subscribe(String.class, s -> {
            throw new IllegalStateException("sengaja");
        });
        bus.subscribe(String.class, got::add);

        assertEquals(1, bus.publish("x"));
        assertEquals(List.of("x"), got);
    }

    @Test
    void listenerMaySubscribeDuringPublish() {
        EventBus bus = new EventBus();
        bus.subscribe(String.class, s -> bus.subscribe(String.class, t -> { }));
        assertDoesNotThrow(() -> bus.publish("x"));
        assertEquals(2, bus.listenerCount(String.class));
    }

    @Test
    void concurrentPublishDeliversEveryEvent() throws InterruptedException {
        EventBus bus = new EventBus();
        AtomicInteger count = new AtomicInteger();
        bus.subscribe(Integer.class, i -> count.incrementAndGet());

        int threads = 4;
        int perThread = 1000;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                start.await();
                for (int i = 0; i < perThread; i++) {
                    bus.publish(i);
                }
                return null;
            });
        }
        start.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(threads * perThread, count.get());
    }

    @Test
    void rejectsNulls() {
        EventBus bus = new EventBus();
        assertThrows(IllegalArgumentException.class, () -> bus.publish(null));
        assertThrows(IllegalArgumentException.class, () -> bus.subscribe(String.class, null));
    }
}
