package nangorblast.input;

/** Kode tombol khusus. Karakter biasa memakai kode char-nya sendiri. */
public final class Keys {
    public static final int EOF = -1;
    public static final int TIMEOUT = -2;
    public static final int UP = 0xE000;
    public static final int DOWN = 0xE001;
    public static final int RIGHT = 0xE002;
    public static final int LEFT = 0xE003;
    /** Escape sequence yang tidak dikenali. */
    public static final int UNKNOWN_SEQUENCE = 0xE0FF;
    public static final int BACKSPACE = 8;
    public static final int DEL = 127;
    public static final int ESC = 27;
    public static final int CTRL_C = 3;

    private Keys() {
    }
}
