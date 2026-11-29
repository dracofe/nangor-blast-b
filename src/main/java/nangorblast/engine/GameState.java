package nangorblast.engine;

/** Kondisi permainan (F09.2). */
public enum GameState {
    MENU, PLAYING, PAUSED, WIN, LOSE;

    public boolean isGameOver() {
        return this == WIN || this == LOSE;
    }
}
