package nangorblast.engine.state;

import nangorblast.engine.GameState;
import nangorblast.input.InputAction;
import nangorblast.view.GameView;

/** State Pattern: setiap GameState punya perilaku input, update, dan tampilan sendiri. */
public interface GameStateHandler {
    GameState getState();

    void handleInput(InputAction action);

    void update(double deltaSeconds);

    void render(GameView view);

    void onEnter();

    void onExit();
}
