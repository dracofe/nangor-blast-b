package nangorblast.engine.state;

import nangorblast.common.InvalidMapException;
import nangorblast.common.MapLoadException;
import nangorblast.common.Position;
import nangorblast.engine.GameEngine;
import nangorblast.engine.GameState;
import nangorblast.input.InputAction;
import nangorblast.input.Keys;
import nangorblast.map.GameMap;
import nangorblast.map.GateState;
import nangorblast.map.MapMaker;
import nangorblast.map.MapRepository;
import nangorblast.map.MapValidator;
import nangorblast.map.Tile;
import nangorblast.map.block.DestructibleBlock;
import nangorblast.powerup.PowerUpType;
import nangorblast.view.GameView;
import nangorblast.view.MapEditorSnapshot;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Interactive Map Maker state handler (B03) decoupled from rendering via MapEditorSnapshot.
 */
public class MapMakerState extends AbstractStateHandler {

    public enum Tool {
        WALKABLE('.', "Walkable (.)", "Kosongkan tile menjadi jalan"),
        INDESTRUCTIBLE('#', "Indestructible (#)", "Blok permanen tak bisa dihancurkan"),
        DESTRUCTIBLE('D', "Destructible (D)", "Blok yang bisa dihancurkan semua bomb"),
        REINFORCED('R', "Reinforced (R)", "Blok kuat: hanya hancur oleh Pumped Bomb"),
        WATER('W', "Water (W)", "Air: memperlambat gerak player 50%"),
        SWITCH('S', "Switch (S)", "Sakelar: membuka/menutup seluruh Gate"),
        GATE('G', "Gate (G)", "Gerbang tertutup sampai Switch diinjak"),
        LAVA('H', "Lava (H)", "Tile lava lingkungan"),
        ICE('I', "Ice (I)", "Tile es lingkungan"),
        LASER('L', "Laser (L)", "Perangkap laser lingkungan"),
        PLAYER('P', "Player (P)", "Titik spawn Player (wajib tepat 1)"),
        ENEMY('E', "Enemy (E)", "Titik spawn Normal Enemy (wajib tepat 5)"),
        BOSS('B', "Boss (B)", "Titik spawn Boss (wajib tepat 1)"),
        EXIT('X', "Exit (X)", "Pintu keluar (wajib tepat 1)"),
        POWERUP_BOMB('+', "Bomb Up (+)", "Power-Up di tile '.' atau tersembunyi di 'D'"),
        POWERUP_FIRE('f', "Fire Up (f)", "Power-Up di tile '.' atau tersembunyi di 'D'"),
        POWERUP_SPEED('s', "Speed Up (s)", "Power-Up di tile '.' atau tersembunyi di 'D'"),
        POWERUP_REMOTE('r', "Remote (r)", "Remote Detonator (wajib >= 1 dapat diambil)"),
        POWERUP_HEART('h', "Heart (h)", "Power-Up nyawa di '.' atau tersembunyi di 'D'");

        private final char symbol;
        private final String label;
        private final String description;

        Tool(char symbol, String label, String description) {
            this.symbol = symbol;
            this.label = label;
            this.description = description;
        }

        public char symbol() {
            return symbol;
        }

        public String label() {
            return label;
        }

        public String description() {
            return description;
        }
    }

    private static final int MAX_FILENAME_LEN = 32;
    private static final List<String> TOOL_LABELS = Arrays.stream(Tool.values()).map(Tool::label).toList();

    private final MapMaker maker = new MapMaker();
    private int cursorX = 1;
    private int cursorY = 1;
    private int selectedToolIndex = 2; // Destructible (D)
    private MapEditorSnapshot.Mode mode = MapEditorSnapshot.Mode.EDIT;
    private List<MapRepository.MapEntry> fileEntries = List.of();
    private int selectedFileIndex;
    private StringBuilder filenameInput = new StringBuilder();
    private String currentMapName = "";
    private boolean lastValid;
    private List<String> messages = List.of();
    private boolean rawKeysHandledThisTick;

    public MapMakerState(GameEngine engine) {
        super(engine, GameState.MAP_MAKER);
    }

    @Override
    public void onEnter() {
        mode = MapEditorSnapshot.Mode.EDIT;
        cursorX = 1;
        cursorY = 1;
        rawKeysHandledThisTick = false;
        engine.getInputHandler().drainRawKeys();
        if (currentMapName.isEmpty()) {
            currentMapName = engine.getMapRepository().nextAvailableCustomName();
        }
        refreshValidationSummary(false);
    }

    @Override
    public void handleInput(InputAction action) {
        if (mode == MapEditorSnapshot.Mode.SAVE_PROMPT) {
            handleSavePromptInput(action);
            return;
        }
        engine.getInputHandler().drainRawKeys();

        if (mode == MapEditorSnapshot.Mode.LOAD_LIST) {
            handleLoadListInput(action);
            return;
        }

        handleEditInput(action);
    }

    private void handleEditInput(InputAction action) {
        GameMap map = maker.getGameMap();
        switch (action) {
            case MOVE_UP -> cursorY = Math.max(0, cursorY - 1);
            case MOVE_DOWN -> cursorY = Math.min(map.getHeight() - 1, cursorY + 1);
            case MOVE_LEFT -> cursorX = Math.max(0, cursorX - 1);
            case MOVE_RIGHT -> cursorX = Math.min(map.getWidth() - 1, cursorX + 1);
            case TOOL_PREV -> selectedToolIndex = move(selectedToolIndex, -1, Tool.values().length);
            case TOOL_NEXT -> selectedToolIndex = move(selectedToolIndex, 1, Tool.values().length);
            case SELECT_NORMAL -> selectedToolIndex = Tool.WALKABLE.ordinal();
            case SELECT_PUMPED -> selectedToolIndex = Tool.WATER.ordinal();
            case SELECT_REMOTE -> selectedToolIndex = Tool.PLAYER.ordinal();
            case PLACE_BOMB, CONFIRM -> applySelectedTool();
            case CLEAR_TILE -> {
                maker.clearTile(cursorX, cursorY);
                refreshValidationSummary(false);
            }
            case VALIDATE_MAP -> refreshValidationSummary(true);
            case SAVE_MAP -> beginSavePrompt();
            case LOAD_MAP -> beginLoadList();
            case NEW_MAP -> {
                maker.createNewMap();
                currentMapName = engine.getMapRepository().nextAvailableCustomName();
                lastValid = false;
                messages = List.of("Map baru 14x10 dibuat.");
            }
            case BACK -> engine.backToMenu();
            default -> { }
        }
    }

    private void applySelectedTool() {
        Tool tool = Tool.values()[selectedToolIndex];
        Position pos = new Position(cursorX, cursorY);
        switch (tool) {
            case WALKABLE -> maker.clearTile(cursorX, cursorY);
            case INDESTRUCTIBLE -> maker.placeIndestructibleBlock(cursorX, cursorY);
            case DESTRUCTIBLE -> maker.placeDestructibleBlock(cursorX, cursorY);
            case REINFORCED -> maker.placeReinforcedBlock(cursorX, cursorY);
            case WATER -> maker.placeWaterTile(cursorX, cursorY);
            case SWITCH -> maker.placeSwitch(cursorX, cursorY);
            case GATE -> maker.placeGate(cursorX, cursorY, GateState.CLOSED);
            case LAVA -> maker.placeLavaTile(cursorX, cursorY);
            case ICE -> maker.placeIceTile(cursorX, cursorY);
            case LASER -> maker.placeLaserTile(cursorX, cursorY);
            case PLAYER -> maker.setPlayerSpawn(cursorX, cursorY);
            case ENEMY -> {
                if (maker.getGameMap().getNormalEnemySpawns().contains(pos)) {
                    maker.removeNormalEnemySpawn(cursorX, cursorY);
                } else {
                    maker.addNormalEnemySpawn(cursorX, cursorY);
                }
            }
            case BOSS -> maker.setBossSpawn(cursorX, cursorY);
            case EXIT -> maker.setExit(cursorX, cursorY);
            case POWERUP_BOMB -> maker.placePowerUp(cursorX, cursorY, PowerUpType.BOMB_UP);
            case POWERUP_FIRE -> maker.placePowerUp(cursorX, cursorY, PowerUpType.FIRE_UP);
            case POWERUP_SPEED -> maker.placePowerUp(cursorX, cursorY, PowerUpType.SPEED_UP);
            case POWERUP_REMOTE -> maker.placePowerUp(cursorX, cursorY, PowerUpType.REMOTE_DETONATOR);
            case POWERUP_HEART -> maker.placePowerUp(cursorX, cursorY, PowerUpType.HEART);
        }
        refreshValidationSummary(false);
    }

    private void beginLoadList() {
        fileEntries = engine.getMapRepository().listMaps();
        selectedFileIndex = 0;
        mode = MapEditorSnapshot.Mode.LOAD_LIST;
        if (fileEntries.isEmpty()) {
            messages = List.of("Belum ada file map di " + engine.getMapRepository().getMapsDir());
        } else {
            messages = List.of("Pilih map lalu Enter untuk edit, Esc untuk batal.");
        }
    }

    private void handleLoadListInput(InputAction action) {
        if (fileEntries.isEmpty()) {
            if (action == InputAction.BACK || action == InputAction.CONFIRM) {
                mode = MapEditorSnapshot.Mode.EDIT;
                refreshValidationSummary(false);
            }
            return;
        }
        switch (action) {
            case MOVE_UP -> selectedFileIndex = move(selectedFileIndex, -1, fileEntries.size());
            case MOVE_DOWN -> selectedFileIndex = move(selectedFileIndex, 1, fileEntries.size());
            case CONFIRM -> {
                MapRepository.MapEntry chosen = fileEntries.get(selectedFileIndex);
                try {
                    maker.loadFromFile(chosen.path());
                    currentMapName = stripTxt(chosen.name());
                    mode = MapEditorSnapshot.Mode.EDIT;
                    lastValid = true;
                    messages = List.of("Berhasil memuat: " + chosen.name());
                } catch (MapLoadException | InvalidMapException e) {
                    messages = List.of("Gagal memuat " + chosen.name() + ": " + e.getMessage());
                }
            }
            case BACK -> {
                mode = MapEditorSnapshot.Mode.EDIT;
                refreshValidationSummary(false);
            }
            default -> { }
        }
    }

    private void beginSavePrompt() {
        MapValidator.ValidationResult result = maker.validate();
        lastValid = result.isValid();
        if (!result.isValid()) {
            messages = new ArrayList<>(result.getErrors());
            return;
        }
        fileEntries = engine.getMapRepository().listMaps();
        selectedFileIndex = 0;
        String baseName = (currentMapName == null || currentMapName.isBlank()
                || MapRepository.DEFAULT_MAP_FILENAME.equalsIgnoreCase(currentMapName + ".txt"))
                ? engine.getMapRepository().nextAvailableCustomName()
                : currentMapName;
        filenameInput = new StringBuilder(baseName);
        mode = MapEditorSnapshot.Mode.SAVE_PROMPT;
        engine.getInputHandler().drainRawKeys();
        messages = List.of("Ketik nama map (a-z, 0-9, -, _) lalu Enter untuk simpan. Esc batal.");
    }

    private void handleSavePromptInput(InputAction action) {
        List<Integer> rawKeys = engine.getInputHandler().drainRawKeys();
        if (!rawKeys.isEmpty()) {
            rawKeysHandledThisTick = true;
            for (int key : rawKeys) {
                if (key == Keys.ESC) {
                    mode = MapEditorSnapshot.Mode.EDIT;
                    refreshValidationSummary(false);
                    return;
                }
                if (key == '\n' || key == '\r') {
                    executeSave();
                    return;
                }
                if (key == Keys.BACKSPACE || key == Keys.DEL) {
                    if (!filenameInput.isEmpty()) {
                        filenameInput.deleteCharAt(filenameInput.length() - 1);
                    }
                    continue;
                }
                if (isAllowedFilenameChar(key) && filenameInput.length() < MAX_FILENAME_LEN) {
                    filenameInput.append((char) key);
                }
            }
            return;
        }
        if (rawKeysHandledThisTick) {
            return;
        }

        // Fallback when InputActions are offered directly (e.g., deterministic unit tests)
        switch (action) {
            case CONFIRM -> executeSave();
            case BACK -> {
                mode = MapEditorSnapshot.Mode.EDIT;
                refreshValidationSummary(false);
            }
            default -> { }
        }
    }

    private void executeSave() {
        String name = filenameInput.toString().trim();
        if (name.isEmpty()) {
            messages = List.of("Nama file map tidak boleh kosong.");
            return;
        }
        try {
            Path saved = engine.getMapRepository().saveValidated(maker, name);
            currentMapName = stripTxt(saved.getFileName().toString());
            engine.selectMapPath(saved.toString());
            mode = MapEditorSnapshot.Mode.EDIT;
            lastValid = true;
            messages = List.of("Tersimpan ke " + saved + " (aktif untuk Start Game).");
        } catch (InvalidMapException e) {
            lastValid = false;
            messages = e.getValidationErrors().isEmpty()
                    ? List.of(e.getMessage())
                    : new ArrayList<>(e.getValidationErrors());
            mode = MapEditorSnapshot.Mode.EDIT;
        } catch (IllegalArgumentException | IOException e) {
            messages = List.of("Gagal menyimpan map: " + e.getMessage());
        }
    }

    private void refreshValidationSummary(boolean showSuccessMessage) {
        MapValidator.ValidationResult result = maker.validate();
        lastValid = result.isValid();
        if (result.isValid()) {
            messages = showSuccessMessage
                    ? List.of("Map VALID! Siap disimpan (tekan K).")
                    : List.of();
        } else {
            messages = new ArrayList<>(result.getErrors());
        }
    }

    private static boolean isAllowedFilenameChar(int key) {
        return (key >= 'a' && key <= 'z')
                || (key >= 'A' && key <= 'Z')
                || (key >= '0' && key <= '9')
                || key == '-'
                || key == '_';
    }

    private static String stripTxt(String filename) {
        return filename.toLowerCase().endsWith(".txt")
                ? filename.substring(0, filename.length() - 4)
                : filename;
    }

    @Override
    public void update(double deltaSeconds) {
        rawKeysHandledThisTick = false;
    }

    @Override
    public void render(GameView view) {
        view.showMapMaker(buildSnapshot());
    }

    public MapEditorSnapshot buildSnapshot() {
        GameMap map = maker.getGameMap();
        int w = map.getWidth();
        int h = map.getHeight();
        StringBuilder grid = new StringBuilder(w * h);
        StringBuilder hidden = new StringBuilder(w * h);
        int remoteCount = 0;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Position pos = new Position(x, y);
                Tile tile = map.getTile(pos);
                char sym;
                if (pos.equals(map.getPlayerSpawn())) {
                    sym = 'P';
                } else if (map.getNormalEnemySpawns().contains(pos)) {
                    sym = 'E';
                } else if (pos.equals(map.getBossSpawn())) {
                    sym = 'B';
                } else {
                    sym = tile != null ? tile.getSymbol() : '.';
                }
                grid.append(sym);

                char hiddenSym = ' ';
                if (tile != null && tile.hasBlock() && tile.getBlock() instanceof DestructibleBlock dBlock
                        && dBlock.getHiddenPowerUp() != null) {
                    hiddenSym = dBlock.getHiddenPowerUp().getSymbol();
                    if (dBlock.getHiddenPowerUp().getType() == PowerUpType.REMOTE_DETONATOR) {
                        remoteCount++;
                    }
                } else if (tile != null && tile.hasPowerUp()
                        && tile.getPowerUp().getType() == PowerUpType.REMOTE_DETONATOR) {
                    remoteCount++;
                }
                hidden.append(hiddenSym);
            }
        }

        List<String> fileLabels = new ArrayList<>();
        for (MapRepository.MapEntry entry : fileEntries) {
            fileLabels.add(entry.name() + (entry.valid() ? " [VALID]" : " [INVALID]"));
        }

        Tool tool = Tool.values()[selectedToolIndex];
        return new MapEditorSnapshot(
                w,
                h,
                grid.toString(),
                hidden.toString(),
                cursorX,
                cursorY,
                TOOL_LABELS,
                selectedToolIndex,
                tool.description(),
                map.getPlayerSpawn() == null ? 0 : 1,
                map.getNormalEnemySpawns().size(),
                map.getBossSpawn() == null ? 0 : 1,
                map.getExitPosition() == null ? 0 : 1,
                remoteCount,
                mode,
                fileLabels,
                selectedFileIndex,
                filenameInput.toString(),
                currentMapName,
                lastValid,
                messages
        );
    }
}
