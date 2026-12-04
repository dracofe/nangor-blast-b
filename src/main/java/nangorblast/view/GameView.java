package nangorblast.view;

import nangorblast.core.GameContext;

import java.util.List;

/** Tampilan permainan (Strategy): CLI sekarang, GUI (B01) nanti cukup implementasi baru. */
public interface GameView {
    void open();

    void close();

    /** Print Map (F09.3 langkah 5) beserta nyawa, score, dan timer. */
    void render(GameContext ctx, WorldView world);

    void showMenu(List<String> options, int selected, String message);

    void showHowToPlay(List<String> controlLines);

    void showPause(GameContext ctx, WorldView world, List<String> options, int selected, String message);

    void showGameOver(GameContext ctx, WorldView world, boolean win, List<String> options, int selected, String message);

    default void showMapSelect(List<String> options, int selected, String activeMapName, String message) {
    }

    default void showMapMaker(MapEditorSnapshot snapshot) {
    }
}
