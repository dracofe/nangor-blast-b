package nangorblast.view.gui;

import nangorblast.input.Keys;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;
import java.awt.event.KeyEvent;

import static org.junit.jupiter.api.Assertions.*;

class SwingKeySourceTest {
    private final SwingKeySource source = new SwingKeySource();
    private final JPanel origin = new JPanel();

    private KeyEvent event(int code, int modifiers) {
        return new KeyEvent(origin, KeyEvent.KEY_PRESSED, 0, modifiers, code, KeyEvent.CHAR_UNDEFINED);
    }

    private int press(int code) {
        source.keyPressed(event(code, 0));
        int key = source.readKey(5);
        source.keyReleased(event(code, 0));
        return key;
    }

    @Test
    void mapsGameKeys() {
        assertEquals('w', press(KeyEvent.VK_W));
        assertEquals('b', press(KeyEvent.VK_B));
        assertEquals('3', press(KeyEvent.VK_3));
        assertEquals('2', press(KeyEvent.VK_NUMPAD2));
        assertEquals(' ', press(KeyEvent.VK_SPACE));
        assertEquals('\n', press(KeyEvent.VK_ENTER));
        assertEquals(Keys.UP, press(KeyEvent.VK_UP));
        assertEquals(Keys.UNKNOWN_SEQUENCE, press(KeyEvent.VK_F5));
    }

    @Test
    void modifiersAloneAreIgnored() {
        assertEquals(Keys.TIMEOUT, press(KeyEvent.VK_SHIFT));
        source.keyPressed(event(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        assertEquals(Keys.TIMEOUT, source.readKey(5));
        source.keyPressed(event(KeyEvent.VK_C, KeyEvent.CTRL_DOWN_MASK));
        assertEquals(Keys.CTRL_C, source.readKey(5));
    }

    @Test
    void shortTapEmitsOnce() {
        assertEquals('d', press(KeyEvent.VK_D));
        assertEquals(Keys.TIMEOUT, source.readKey(5));
    }

    @Test
    void heldMovementRepeatsUntilReleased() {
        source.keyPressed(event(KeyEvent.VK_D, 0));
        assertEquals('d', source.readKey(5));
        assertEquals('d', source.readKey(220));
        assertEquals('d', source.readKey(5));
        source.keyReleased(event(KeyEvent.VK_D, 0));
        assertEquals(Keys.TIMEOUT, source.readKey(5));
    }

    @Test
    void heldActionDoesNotRepeat() {
        source.keyPressed(event(KeyEvent.VK_B, 0));
        assertEquals('b', source.readKey(5));
        assertEquals(Keys.TIMEOUT, source.readKey(220));
    }

    @Test
    void latestDirectionWinsAndFallsBack() {
        source.keyPressed(event(KeyEvent.VK_D, 0));
        source.keyPressed(event(KeyEvent.VK_S, 0));
        source.readKey(5);
        source.readKey(5);
        assertEquals('s', source.readKey(220));
        source.keyReleased(event(KeyEvent.VK_S, 0));
        assertEquals('d', source.readKey(5));
    }

    @Test
    void losingFocusReleasesKeys() {
        source.keyPressed(event(KeyEvent.VK_D, 0));
        source.readKey(5);
        source.releaseAll();
        assertEquals(Keys.TIMEOUT, source.readKey(220));
    }

    @Test
    void quitIsDeliveredEvenWhenQueueIsFull() {
        for (int i = 0; i < 400; i++) {
            source.keyPressed(event(KeyEvent.VK_B, 0));
        }
        source.requestQuit();
        assertEquals(Keys.CTRL_C, source.readKey(5));
    }
}
