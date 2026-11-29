package nangorblast.input;

import nangorblast.common.TerminalNotSupportedException;

import java.io.IOException;

/** Sumber tombol real-time (Strategy): JLine, stty, atau palsu untuk tes. */
public interface KeySource extends AutoCloseable {
    /** Masuk raw mode. @throws TerminalNotSupportedException jika terminal tidak mendukung. */
    void open() throws TerminalNotSupportedException;

    /**
     * Membaca satu tombol.
     * @return kode tombol, {@link Keys#TIMEOUT} jika tidak ada input dalam timeoutMs, atau {@link Keys#EOF}
     */
    int readKey(long timeoutMs) throws IOException;

    /** Mengembalikan terminal ke mode semula. Aman dipanggil berulang. */
    @Override
    void close();
}
