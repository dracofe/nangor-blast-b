package nangorblast.input;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pembaca input di thread sendiri ("input-thread"). Thread ini TIDAK menyentuh state permainan:
 * ia hanya menaruh {@link InputAction} ke antrean thread-safe, dan game loop mengambilnya
 * (drain) di awal tiap tick. Dengan begitu hanya satu thread yang mengubah state.
 */
public class InputHandler {
    private static final Logger LOG = Logger.getLogger(InputHandler.class.getName());
    private static final int QUEUE_CAPACITY = 256;
    private static final long POLL_MS = 50;

    private final KeySource source;
    private final Map<Integer, InputAction> keyMap;
    private final BlockingQueue<InputAction> keyQueue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);
    private final BlockingQueue<Integer> rawKeyQueue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);
    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile Thread inputThread;

    public InputHandler(KeySource source) {
        this(source, defaultKeyMap());
    }

    public InputHandler(KeySource source, Map<Integer, InputAction> keyMap) {
        this.source = source;
        this.keyMap = new HashMap<>(keyMap);
    }

    /** Pemetaan tombol bawaan (huruf dicocokkan tanpa membedakan besar/kecil). */
    public static Map<Integer, InputAction> defaultKeyMap() {
        Map<Integer, InputAction> m = new HashMap<>();
        m.put((int) 'w', InputAction.MOVE_UP);
        m.put((int) 's', InputAction.MOVE_DOWN);
        m.put((int) 'a', InputAction.MOVE_LEFT);
        m.put((int) 'd', InputAction.MOVE_RIGHT);
        m.put(Keys.UP, InputAction.MOVE_UP);
        m.put(Keys.DOWN, InputAction.MOVE_DOWN);
        m.put(Keys.LEFT, InputAction.MOVE_LEFT);
        m.put(Keys.RIGHT, InputAction.MOVE_RIGHT);
        m.put((int) ' ', InputAction.PLACE_BOMB);
        m.put((int) 'b', InputAction.PLACE_BOMB);
        m.put((int) '1', InputAction.SELECT_NORMAL);
        m.put((int) '2', InputAction.SELECT_PUMPED);
        m.put((int) 'e', InputAction.SELECT_PUMPED);
        m.put((int) '3', InputAction.SELECT_REMOTE);
        m.put((int) 'q', InputAction.DETONATE);
        m.put((int) 'p', InputAction.PAUSE);
        m.put((int) '\n', InputAction.CONFIRM);
        m.put((int) '\r', InputAction.CONFIRM);
        m.put(Keys.CTRL_C, InputAction.QUIT);
        m.put((int) '[', InputAction.TOOL_PREV);
        m.put((int) ']', InputAction.TOOL_NEXT);
        m.put((int) 'c', InputAction.CLEAR_TILE);
        m.put((int) 'v', InputAction.VALIDATE_MAP);
        m.put((int) 'k', InputAction.SAVE_MAP);
        m.put((int) 'l', InputAction.LOAD_MAP);
        m.put((int) 'n', InputAction.NEW_MAP);
        m.put(Keys.ESC, InputAction.BACK);
        return m;
    }

    /** Membuka terminal dan memulai thread input. @throws nangorblast.common.TerminalNotSupportedException */
    public synchronized void start() {
        if (running.get()) {
            return;
        }
        source.open();
        running.set(true);
        Thread t = new Thread(this::readLoop, "input-thread");
        t.setDaemon(true);
        inputThread = t;
        t.start();
    }

    private void readLoop() {
        try {
            while (running.get()) {
                int key = source.readKey(POLL_MS);
                if (key == Keys.TIMEOUT) {
                    continue;
                }
                if (key == Keys.EOF) {
                    offer(InputAction.QUIT);
                    break;
                }
                rawKeyQueue.offer(key);
                offer(translate(key));
            }
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Gagal membaca input, permainan dihentikan", e);
            offer(InputAction.QUIT);
        }
    }

    public synchronized void stop() {
        running.set(false);
        Thread t = inputThread;
        if (t != null && t != Thread.currentThread()) {
            try {
                t.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        inputThread = null;
        source.close();
    }

    /** Menerjemahkan kode tombol menjadi aksi; tombol tak dikenal menjadi UNKNOWN. */
    public InputAction translate(int key) {
        int normalized = (key >= 'A' && key <= 'Z') ? Character.toLowerCase(key) : key;
        return keyMap.getOrDefault(normalized, InputAction.UNKNOWN);
    }

    /** Memasukkan aksi ke antrean. False jika antrean penuh (aksi dibuang). Dipakai juga oleh tes/GUI. */
    public boolean offer(InputAction action) {
        return keyQueue.offer(action);
    }

    public Optional<InputAction> poll() {
        return Optional.ofNullable(keyQueue.poll());
    }

    /** Mengambil semua aksi yang menunggu, berurutan. Dipanggil oleh game loop. */
    public List<InputAction> drain() {
        List<InputAction> out = new ArrayList<>();
        keyQueue.drainTo(out);
        return out;
    }

    /** Mengambil karakter/kode tombol mentah yang menunggu (dipakai untuk input teks di Map Maker). */
    public List<Integer> drainRawKeys() {
        List<Integer> out = new ArrayList<>();
        rawKeyQueue.drainTo(out);
        return out;
    }

    public void clear() {
        keyQueue.removeIf(action -> action != InputAction.QUIT);
        rawKeyQueue.clear();
    }

    /** Daftar kontrol untuk layar How to Play, dibangun dari keyMap sehingga selalu sesuai kenyataan. */
    public List<String> describeControls() {
        Map<InputAction, java.util.SortedSet<String>> keysByAction = new TreeMap<>();
        for (Map.Entry<Integer, InputAction> e : keyMap.entrySet()) {
            if (isEditorOnly(e.getValue())) {
                continue;
            }
            keysByAction.computeIfAbsent(e.getValue(), k -> new java.util.TreeSet<>()).add(keyName(e.getKey()));
        }
        List<String> lines = new ArrayList<>();
        for (Map.Entry<InputAction, java.util.SortedSet<String>> e : keysByAction.entrySet()) {
            lines.add(String.format("%-22s : %s", label(e.getKey()), String.join(", ", e.getValue())));
        }
        return lines;
    }

    private static boolean isEditorOnly(InputAction a) {
        return switch (a) {
            case TOOL_PREV, TOOL_NEXT, CLEAR_TILE, VALIDATE_MAP, SAVE_MAP, LOAD_MAP, NEW_MAP, BACK -> true;
            default -> false;
        };
    }

    private static String label(InputAction a) {
        return switch (a) {
            case MOVE_UP -> "Gerak atas";
            case MOVE_DOWN -> "Gerak bawah";
            case MOVE_LEFT -> "Gerak kiri";
            case MOVE_RIGHT -> "Gerak kanan";
            case PLACE_BOMB -> "Pasang bomb";
            case SELECT_NORMAL -> "Pilih Normal Bomb";
            case SELECT_PUMPED -> "Pilih Pumped Bomb";
            case SELECT_REMOTE -> "Pilih Remote Bomb";
            case DETONATE -> "Detonasi Remote Bomb";
            case PAUSE -> "Pause / lanjut";
            case CONFIRM -> "Konfirmasi (menu)";
            case QUIT -> "Keluar paksa";
            case TOOL_PREV -> "Alat sebelumnya";
            case TOOL_NEXT -> "Alat berikutnya";
            case CLEAR_TILE -> "Hapus tile";
            case VALIDATE_MAP -> "Validasi map";
            case SAVE_MAP -> "Simpan map";
            case LOAD_MAP -> "Muat map";
            case NEW_MAP -> "Map baru";
            case BACK -> "Kembali";
            case UNKNOWN -> "Tidak dikenal";
        };
    }

    private static String keyName(int key) {
        return switch (key) {
            case Keys.UP -> "Panah atas";
            case Keys.DOWN -> "Panah bawah";
            case Keys.LEFT -> "Panah kiri";
            case Keys.RIGHT -> "Panah kanan";
            case Keys.ESC -> "Esc";
            case Keys.CTRL_C -> "Ctrl+C";
            case ' ' -> "Spasi";
            case '\n', '\r' -> "Enter";
            default -> String.valueOf((char) key).toUpperCase();
        };
    }
}
