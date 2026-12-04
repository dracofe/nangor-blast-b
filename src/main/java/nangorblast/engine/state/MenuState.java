package nangorblast.engine.state;

import nangorblast.engine.GameEngine;
import nangorblast.engine.GameState;
import nangorblast.common.InvalidInputException;
import nangorblast.input.InputAction;
import nangorblast.view.GameView;

import java.util.Arrays;
import java.util.List;

/** Menu utama (F09.1): Start Game, How to Play, Exit, dengan validasi input. */
public class MenuState extends AbstractStateHandler {
    private static final List<String> LABELS =
            Arrays.stream(MenuOption.values()).map(MenuOption::label).toList();

    private int selected;
    private boolean showingHelp;
    private String message = "";

    public MenuState(GameEngine engine) {
        super(engine, GameState.MENU);
    }

    @Override
    public void onEnter() {
        showingHelp = false;
        message = engine.consumeNotice();
    }

    @Override
    public void handleInput(InputAction action) {
        if (showingHelp) {
            if (action == InputAction.CONFIRM || action == InputAction.PAUSE) {
                showingHelp = false; // F09.1.2.4: kembali ke menu utama
            }
            return;
        }
        switch (action) {
            case MOVE_UP -> {
                selected = move(selected, -1, LABELS.size());
                message = "";
            }
            case MOVE_DOWN -> {
                selected = move(selected, 1, LABELS.size());
                message = "";
            }
            case CONFIRM -> activate();
            default -> message = "Input tidak valid. Gunakan W/S (atau panah) lalu Enter."; // F09.1.2.6
        }
    }

    private void activate() {
        MenuOption option;
        try {
            option = MenuOption.fromIndex(selected);
        } catch (InvalidInputException e) {
            message = e.getMessage();
            return;
        }
        message = "";
        switch (option) {
            case START_GAME -> {
                if (!engine.startNewGame()) {
                    message = engine.consumeNotice();
                }
            }
            case HOW_TO_PLAY -> showingHelp = true;
            case SELECT_MAP -> engine.openMapSelect();
            case MAP_MAKER -> engine.openMapMaker();
            case EXIT -> engine.requestQuit();
        }
    }

    @Override
    public void update(double deltaSeconds) {
    }

    @Override
    public void render(GameView view) {
        if (showingHelp) {
            view.showHowToPlay(engine.getInputHandler().describeControls());
        } else {
            view.showMenu(LABELS, selected, message);
        }
    }
}
