package nangorblast.input;

import nangorblast.support.ScriptedKeySource;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputHandlerTest {
    @Test
    void translatesDefaultKeysCaseInsensitively() {
        InputHandler h = new InputHandler(new ScriptedKeySource(false));
        assertEquals(InputAction.MOVE_UP, h.translate('w'));
        assertEquals(InputAction.MOVE_UP, h.translate('W'));
        assertEquals(InputAction.MOVE_LEFT, h.translate(Keys.LEFT));
        assertEquals(InputAction.PLACE_BOMB, h.translate(' '));
        assertEquals(InputAction.PAUSE, h.translate('p'));
        assertEquals(InputAction.CONFIRM, h.translate('\n'));
        assertEquals(InputAction.QUIT, h.translate(Keys.CTRL_C));
        assertEquals(InputAction.UNKNOWN, h.translate('z'));
    }

    @Test
    void offerPollDrainAndClear() {
        InputHandler h = new InputHandler(new ScriptedKeySource(false));
        assertTrue(h.poll().isEmpty());
        h.offer(InputAction.MOVE_UP);
        h.offer(InputAction.PLACE_BOMB);
        assertEquals(InputAction.MOVE_UP, h.poll().orElseThrow());
        h.offer(InputAction.PAUSE);
        assertEquals(List.of(InputAction.PLACE_BOMB, InputAction.PAUSE), h.drain());
        assertTrue(h.drain().isEmpty());
        h.offer(InputAction.PAUSE);
        h.clear();
        assertTrue(h.drain().isEmpty());
    }

    @Test
    void clearKeepsQuit() {
        InputHandler h = new InputHandler(new ScriptedKeySource(false));
        h.offer(InputAction.MOVE_UP);
        h.offer(InputAction.QUIT);
        h.clear();
        assertEquals(List.of(InputAction.QUIT), h.drain());
    }

    @Test
    void queueIsBoundedAndRejectsWhenFull() {
        InputHandler h = new InputHandler(new ScriptedKeySource(false));
        int accepted = 0;
        for (int i = 0; i < 1000; i++) {
            if (h.offer(InputAction.MOVE_UP)) {
                accepted++;
            }
        }
        assertEquals(256, accepted);
    }

    @Test
    void inputThreadFeedsQueueWithoutBlockingCaller() throws Exception {
        ScriptedKeySource src = new ScriptedKeySource(false, 'w', 'p', 'z');
        InputHandler h = new InputHandler(src);
        h.start();
        try {
            long end = System.currentTimeMillis() + 2000;
            List<InputAction> got = new java.util.ArrayList<>();
            while (got.size() < 3 && System.currentTimeMillis() < end) {
                got.addAll(h.drain());
                Thread.sleep(5);
            }
            assertTrue(src.opened);
            assertEquals(List.of(InputAction.MOVE_UP, InputAction.PAUSE, InputAction.UNKNOWN), got);
        } finally {
            h.stop();
        }
        assertTrue(src.closed);
    }

    @Test
    void describeControlsHasNoDuplicates() {
        List<String> lines = new InputHandler(new ScriptedKeySource(false)).describeControls();
        assertFalse(lines.isEmpty());
        assertEquals(lines.size(), lines.stream().distinct().count());
    }

    // ---- dekode panah (AbstractKeySource) ----

    private static AbstractKeySource raw(int... bytes) {
        return new AbstractKeySource() {
            private int i;
            @Override protected int readRaw(long t) throws IOException {
                return i < bytes.length ? bytes[i++] : Keys.TIMEOUT;
            }
            @Override public void open() { }
            @Override public void close() { }
        };
    }

    @Test
    void decodesArrowSequences() throws Exception {
        assertEquals(Keys.UP, raw(27, '[', 'A').readKey(10));
        assertEquals(Keys.DOWN, raw(27, '[', 'B').readKey(10));
        assertEquals(Keys.RIGHT, raw(27, '[', 'C').readKey(10));
        assertEquals(Keys.LEFT, raw(27, 'O', 'D').readKey(10));
        assertEquals(Keys.UP, raw(27, '[', '1', ';', '5', 'A').readKey(10));
    }

    @Test
    void loneEscAndPlainKeysPassThrough() throws Exception {
        assertEquals(Keys.ESC, raw(27).readKey(10));
        assertEquals('x', raw('x').readKey(10));
        assertEquals(Keys.TIMEOUT, raw().readKey(10));
        assertEquals(Keys.UNKNOWN_SEQUENCE, raw(27, '[', 'Z').readKey(10));
    }
}
