package nangorblast.engine.state;

import nangorblast.common.InvalidMapException;
import nangorblast.common.MapLoadException;
import nangorblast.engine.GameEngine;
import nangorblast.engine.GameState;
import nangorblast.input.InputAction;
import nangorblast.map.MapRepository;
import nangorblast.view.GameView;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Allows selecting default or custom maps from the configured maps directory before starting a game.
 * Blocks selecting/playing invalid maps and reports clear validation errors.
 */
public class MapSelectState extends AbstractStateHandler {
    private List<MapRepository.MapEntry> entries = List.of();
    private int selected;
    private String message = "";

    public MapSelectState(GameEngine engine) {
        super(engine, GameState.MAP_SELECT);
    }

    @Override
    public void onEnter() {
        refreshEntries();
        message = "";
    }

    @Override
    public void handleInput(InputAction action) {
        if (entries.isEmpty()) {
            if (action == InputAction.CONFIRM || action == InputAction.BACK || action == InputAction.PAUSE) {
                engine.backToMenu();
            }
            return;
        }

        switch (action) {
            case MOVE_UP -> {
                selected = move(selected, -1, entries.size());
                message = "";
            }
            case MOVE_DOWN -> {
                selected = move(selected, 1, entries.size());
                message = "";
            }
            case CONFIRM -> selectAndPlay();
            case BACK, PAUSE -> engine.backToMenu();
            default -> message = "Gunakan W/S (atau panah) untuk memilih, Enter untuk main, Esc untuk kembali.";
        }
    }

    private void selectAndPlay() {
        MapRepository.MapEntry chosen = entries.get(selected);
        if (!chosen.valid()) {
            message = "Map tidak valid: " + chosen.errorSummary();
            return;
        }
        try {
            engine.getMapRepository().loadForPlay(chosen.path());
        } catch (MapLoadException | InvalidMapException e) {
            message = "Map gagal dimuat: " + e.getMessage();
            return;
        }

        engine.selectMapPath(chosen.path().toString());
        if (!engine.startNewGame()) {
            message = engine.consumeNotice();
        }
    }

    private void refreshEntries() {
        entries = engine.getMapRepository().listMaps();
        selected = 0;
        String activePath = engine.getActiveMapPath();
        if (activePath != null) {
            Path activeNormalized = Path.of(activePath).normalize();
            for (int i = 0; i < entries.size(); i++) {
                if (entries.get(i).path().normalize().equals(activeNormalized)) {
                    selected = i;
                    break;
                }
            }
        }
    }

    @Override
    public void update(double deltaSeconds) {
    }

    @Override
    public void render(GameView view) {
        List<String> labels = new ArrayList<>();
        if (entries.isEmpty()) {
            labels.add("(Tidak ada map di " + engine.getMapRepository().getMapsDir() + ")");
        } else {
            for (MapRepository.MapEntry entry : entries) {
                String tag = entry.valid() ? "[VALID]" : "[INVALID]";
                labels.add(entry.name() + " " + tag);
            }
        }
        String activeName = engine.getActiveMapPath() == null
                ? ""
                : Path.of(engine.getActiveMapPath()).getFileName().toString();
        view.showMapSelect(labels, selected, activeName, message);
    }
}
