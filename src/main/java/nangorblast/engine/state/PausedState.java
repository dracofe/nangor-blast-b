package nangorblast.engine.state;

import nangorblast.engine.GameEngine;
import nangorblast.engine.GameState;
import nangorblast.input.InputAction;
import nangorblast.view.GameView;

import java.util.List;

/** PAUSED (F09.5): tidak ada update sama sekali, jadi enemy, bomb, lingkungan, dan timer berhenti. */
public class PausedState extends AbstractStateHandler {
    private static final List<String> LABELS = List.of("Resume", "Restart", "Kembali ke Menu Utama");

    private int selected;
    private String message = "";

    public PausedState(GameEngine engine) {
        super(engine, GameState.PAUSED);
    }

    @Override
    public void onEnter() {
        selected = 0;
        message = "";
    }

    @Override
    public void handleInput(InputAction action) {
        switch (action) {
            case MOVE_UP -> selected = move(selected, -1, LABELS.size());
            case MOVE_DOWN -> selected = move(selected, 1, LABELS.size());
            case PAUSE -> engine.resume();
            case CONFIRM -> {
                switch (selected) {
                    case 0 -> engine.resume();
                    case 1 -> {
                        if (!engine.restart()) {
                            message = engine.consumeNotice();
                        }
                    }
                    default -> engine.backToMenu();
                }
            }
            default -> { }
        }
    }

    @Override
    public void update(double deltaSeconds) {
        // sengaja kosong
    }

    @Override
    public void render(GameView view) {
        view.showPause(engine.getContext(), engine.getSession().world(), LABELS, selected, message);
    }
}
