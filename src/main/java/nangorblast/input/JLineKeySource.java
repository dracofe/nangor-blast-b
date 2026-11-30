package nangorblast.input;

import nangorblast.common.TerminalNotSupportedException;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.NonBlockingReader;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JLineKeySource extends AbstractKeySource {
    private static final Logger LOG = Logger.getLogger(JLineKeySource.class.getName());

    private Terminal terminal;
    private Attributes saved;
    private NonBlockingReader reader;

    @Override
    public synchronized void open() {
        try {
            terminal = TerminalBuilder.builder().system(true).dumb(false).build();
            saved = terminal.enterRawMode();
            reader = terminal.reader();
        } catch (IOException | IllegalStateException e) {
            throw new TerminalNotSupportedException("Terminal interaktif tidak ditemukan.", e);
        }
    }

    @Override
    protected int readRaw(long timeoutMs) throws IOException {
        int key = reader.read(timeoutMs);
        return switch (key) {
            case NonBlockingReader.READ_EXPIRED -> Keys.TIMEOUT;
            case NonBlockingReader.EOF -> Keys.EOF;
            default -> key;
        };
    }

    @Override
    public synchronized void close() {
        if (terminal == null) {
            return;
        }
        try {
            terminal.setAttributes(saved);
            terminal.close();
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Terminal gagal dikembalikan", e);
        }
        terminal = null;
    }
}
