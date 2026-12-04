package nangorblast.input;

/** Aksi logis dari pemain. Terpisah dari tombol fisik agar mudah diganti (GUI, 2 pemain). */
public enum InputAction {
    MOVE_UP, MOVE_DOWN, MOVE_LEFT, MOVE_RIGHT,
    PLACE_BOMB, SELECT_NORMAL, SELECT_PUMPED, SELECT_REMOTE, DETONATE,
    PAUSE, CONFIRM, QUIT,
    TOOL_PREV, TOOL_NEXT, CLEAR_TILE, VALIDATE_MAP, SAVE_MAP, LOAD_MAP, NEW_MAP, BACK,
    /** Tombol yang tidak dikenal. Diabaikan saat bermain, memicu pesan kesalahan di menu. */
    UNKNOWN;

    public boolean isMovement() {
        return this == MOVE_UP || this == MOVE_DOWN || this == MOVE_LEFT || this == MOVE_RIGHT;
    }
}
