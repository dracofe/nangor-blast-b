package nangorblast.engine.state;

import nangorblast.engine.GameEngine;
import nangorblast.engine.GameState;
import nangorblast.input.InputAction;
import nangorblast.view.GameView;

import java.util.List;

/** WIN atau LOSE: menampilkan score akhir (F08.1.6), lalu main lagi atau kembali ke menu. */
public class GameOverState extends AbstractStateHandler {
    private static final List<String> LABELS = List.of("Main Lagi", "Kembali ke Menu Utama");

    private int selected;
    private String message = "";

    public GameOverState(GameEngine engine, GameState state) {
        super(engine, state);
        if (!state.isGameOver()) {
            throw new IllegalArgumentException("GameOverState hanya untuk WIN atau LOSE");
        }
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
            case CONFIRM -> {
                if (selected == 0) {
                    if (!engine.restart()) {
                        message = engine.consumeNotice();
                    }
                } else {
                    engine.backToMenu();
                }
            }
            default -> { }
        }
    }

    @Override
    public void update(double deltaSeconds) {
    }

    @Override
    public void render(GameView view) {
        view.showGameOver(engine.getContext(), engine.getSession().world(), getState() == GameState.WIN, LABELS, selected, message);
    }
}
