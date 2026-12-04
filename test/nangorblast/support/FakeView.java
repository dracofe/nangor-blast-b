package nangorblast.support;

import nangorblast.core.GameContext;
import nangorblast.view.GameView;
import nangorblast.view.MapEditorSnapshot;
import nangorblast.view.WorldView;

import java.util.List;

/** GameView palsu: mencatat layar terakhir yang diminta engine. */
public class FakeView implements GameView {
    public volatile String last = "";
    public volatile String message = "";
    public volatile int selected = -1;
    public volatile boolean opened;
    public volatile boolean closed;
    public volatile int renders;
    public volatile MapEditorSnapshot lastEditor;

    @Override public void open() { opened = true; }
    @Override public void close() { closed = true; }

    @Override
    public void render(GameContext ctx, WorldView world) {
        last = "GAME";
        renders++;
    }

    @Override
    public void showMenu(List<String> options, int selected, String message) {
        last = "MENU";
        this.selected = selected;
        this.message = message;
    }

    @Override
    public void showHowToPlay(List<String> controlLines) {
        last = "HELP";
    }

    @Override
    public void showPause(GameContext ctx, WorldView world, List<String> options, int selected, String message) {
        last = "PAUSE";
        this.selected = selected;
        this.message = message;
    }

    @Override
    public void showGameOver(GameContext ctx, WorldView world, boolean win, List<String> options, int selected, String message) {
        last = win ? "WIN" : "LOSE";
        this.selected = selected;
        this.message = message;
    }

    @Override
    public void showMapSelect(List<String> options, int selected, String activeMapName, String message) {
        last = "MAP_SELECT";
        this.selected = selected;
        this.message = message;
    }

    @Override
    public void showMapMaker(MapEditorSnapshot snapshot) {
        last = "MAP_MAKER";
        this.lastEditor = snapshot;
    }
}
