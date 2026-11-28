package nangorblast.patterns;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Observer (publish-subscribe) berbasis tipe event. Modul cukup kenal EventBus dan kelas event,
 * tidak perlu saling memegang referensi.
 *
 * Aman dipanggil dari beberapa thread: daftar listener pakai CopyOnWriteArrayList, jadi listener
 * boleh subscribe atau unsubscribe saat event sedang dikirim. Listener yang melempar exception
 * dicatat ke log dan tidak menghentikan listener lain.
 */
public class EventBus {
    private static final Logger LOG = Logger.getLogger(EventBus.class.getName());

    private final Map<Class<?>, List<Consumer<?>>> listeners = new ConcurrentHashMap<>();

    public <T> void subscribe(Class<T> eventType, Consumer<? super T> listener) {
        if (eventType == null || listener == null) {
            throw new IllegalArgumentException("eventType dan listener tidak boleh null");
        }
        listeners.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public <T> boolean unsubscribe(Class<T> eventType, Consumer<? super T> listener) {
        List<Consumer<?>> list = listeners.get(eventType);
        return list != null && list.remove(listener);
    }

    /**
     * Mengirim event ke listener yang terdaftar untuk kelas event itu persis
     * (bukan superclass-nya). Mengembalikan jumlah listener yang dipanggil.
     */
    @SuppressWarnings("unchecked")
    public <T> int publish(T event) {
        if (event == null) {
            throw new IllegalArgumentException("event tidak boleh null");
        }
        List<Consumer<?>> list = listeners.get(event.getClass());
        if (list == null) {
            return 0;
        }
        int delivered = 0;
        for (Consumer<?> raw : list) {
            try {
                ((Consumer<T>) raw).accept(event);
                delivered++;
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "Listener gagal menangani " + event.getClass().getSimpleName(), e);
            }
        }
        return delivered;
    }

    public int listenerCount(Class<?> eventType) {
        List<Consumer<?>> list = listeners.get(eventType);
        return list == null ? 0 : list.size();
    }
}
