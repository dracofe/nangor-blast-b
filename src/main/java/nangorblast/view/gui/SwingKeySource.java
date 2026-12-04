package nangorblast.view.gui;

import nangorblast.input.KeySource;
import nangorblast.input.Keys;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class SwingKeySource extends KeyAdapter implements KeySource {
    private static final long REPEAT_DELAY_NANOS = TimeUnit.MILLISECONDS.toNanos(180);

    private final BlockingQueue<Integer> queue = new LinkedBlockingQueue<>(256);
    private final Map<Integer, Integer> held = new LinkedHashMap<>();
    private long lastPress;

    @Override
    public void open() {
        queue.clear();
        releaseAll();
    }

    @Override
    public void close() {
        releaseAll();
    }

    @Override
    public int readKey(long timeoutMs) {
        try {
            Integer key = queue.poll(timeoutMs, TimeUnit.MILLISECONDS);
            return key != null ? key : repeatedKey();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Keys.EOF;
        }
    }

    private synchronized int repeatedKey() {
        if (held.isEmpty() || System.nanoTime() - lastPress < REPEAT_DELAY_NANOS) {
            return Keys.TIMEOUT;
        }
        int latest = Keys.TIMEOUT;
        for (int key : held.values()) {
            latest = key;
        }
        return latest;
    }

    @Override
    public synchronized void keyPressed(KeyEvent event) {
        int code = event.getKeyCode();
        if (held.containsKey(code)) {
            return;
        }
        int key = toKey(event);
        if (key == Keys.TIMEOUT) {
            return;
        }
        queue.offer(key);
        if (isMovement(key)) {
            held.put(code, key);
            lastPress = System.nanoTime();
        }
    }

    @Override
    public synchronized void keyReleased(KeyEvent event) {
        held.remove(event.getKeyCode());
    }

    public synchronized void releaseAll() {
        held.clear();
    }

    public void requestQuit() {
        queue.clear();
        releaseAll();
        queue.offer(Keys.CTRL_C);
    }

    private static boolean isMovement(int key) {
        return switch (key) {
            case Keys.UP, Keys.DOWN, Keys.LEFT, Keys.RIGHT, 'w', 'a', 's', 'd' -> true;
            default -> false;
        };
    }

    private static int toKey(KeyEvent event) {
        int code = event.getKeyCode();
        if (event.isControlDown()) {
            return code == KeyEvent.VK_C ? Keys.CTRL_C : Keys.TIMEOUT;
        }
        if (event.isAltDown() || event.isMetaDown()) {
            return Keys.TIMEOUT;
        }
        if (code >= KeyEvent.VK_A && code <= KeyEvent.VK_Z) {
            return 'a' + code - KeyEvent.VK_A;
        }
        if (code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9) {
            return '0' + code - KeyEvent.VK_0;
        }
        if (code >= KeyEvent.VK_NUMPAD0 && code <= KeyEvent.VK_NUMPAD9) {
            return '0' + code - KeyEvent.VK_NUMPAD0;
        }
        if (code == KeyEvent.VK_MINUS) {
            return event.isShiftDown() ? '_' : '-';
        }
        if (code == KeyEvent.VK_UNDERSCORE) {
            return '_';
        }
        return switch (code) {
            case KeyEvent.VK_UP, KeyEvent.VK_KP_UP -> Keys.UP;
            case KeyEvent.VK_DOWN, KeyEvent.VK_KP_DOWN -> Keys.DOWN;
            case KeyEvent.VK_LEFT, KeyEvent.VK_KP_LEFT -> Keys.LEFT;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_KP_RIGHT -> Keys.RIGHT;
            case KeyEvent.VK_SPACE -> ' ';
            case KeyEvent.VK_ENTER -> '\n';
            case KeyEvent.VK_ESCAPE -> Keys.ESC;
            case KeyEvent.VK_BACK_SPACE -> Keys.BACKSPACE;
            case KeyEvent.VK_OPEN_BRACKET -> '[';
            case KeyEvent.VK_CLOSE_BRACKET -> ']';
            case KeyEvent.VK_SHIFT, KeyEvent.VK_CONTROL, KeyEvent.VK_ALT, KeyEvent.VK_META,
                 KeyEvent.VK_WINDOWS, KeyEvent.VK_ALT_GRAPH, KeyEvent.VK_CAPS_LOCK -> Keys.TIMEOUT;
            default -> Keys.UNKNOWN_SEQUENCE;
        };
    }
}
