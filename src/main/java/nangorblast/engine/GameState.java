package nangorblast.engine;

/** Kondisi permainan (F09.2 & B03). */
public enum GameState {
    MENU, MAP_SELECT, MAP_MAKER, PLAYING, PAUSED, WIN, LOSE;

    public boolean isGameOver() {
        return this == WIN || this == LOSE;
    }
}
