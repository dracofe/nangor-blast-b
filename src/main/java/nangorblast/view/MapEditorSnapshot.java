package nangorblast.view;

import java.util.List;

/**
 * Immutable UI snapshot of the Map Maker editor state, keeping view rendering decoupled from map logic.
 */
public record MapEditorSnapshot(
        int width,
        int height,
        String grid,
        String hiddenPowerUps,
        int cursorX,
        int cursorY,
        List<String> toolLabels,
        int selectedToolIndex,
        String selectedToolDescription,
        int playerCount,
        int enemyCount,
        int bossCount,
        int exitCount,
        int remoteDetonatorCount,
        Mode mode,
        List<String> fileOptions,
        int selectedFileIndex,
        String filenameInput,
        String currentMapName,
        boolean valid,
        List<String> messages
) {
    public enum Mode {
        EDIT, LOAD_LIST, SAVE_PROMPT
    }

    public MapEditorSnapshot {
        toolLabels = List.copyOf(toolLabels);
        fileOptions = List.copyOf(fileOptions);
        messages = List.copyOf(messages);
        hiddenPowerUps = hiddenPowerUps == null ? "" : hiddenPowerUps;
        filenameInput = filenameInput == null ? "" : filenameInput;
        currentMapName = currentMapName == null ? "" : currentMapName;
        selectedToolDescription = selectedToolDescription == null ? "" : selectedToolDescription;
    }

    public char tileAt(int x, int y) {
        return grid.charAt(y * width + x);
    }

    public char hiddenPowerUpAt(int x, int y) {
        int idx = y * width + x;
        if (idx < 0 || idx >= hiddenPowerUps.length()) {
            return ' ';
        }
        return hiddenPowerUps.charAt(idx);
    }
}
