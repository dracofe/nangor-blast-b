package nangorblast.map;

import nangorblast.common.InvalidMapException;
import nangorblast.common.MapLoadException;
import nangorblast.common.Position;
import nangorblast.map.block.Block;
import nangorblast.map.block.DestructibleBlock;
import nangorblast.map.block.IndestructibleBlock;
import nangorblast.map.block.ReinforcedBlock;
import nangorblast.powerup.PowerUp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Bonus Feature B03 - Map Maker.
 * Allows creating, editing, validating, saving, and loading game maps.
 */
public class MapMaker {
    private GameMap map;
    private final MapValidator validator;
    private final MapLoader loader;

    public MapMaker() {
        this(new MapValidator(), new MapLoader());
    }

    public MapMaker(MapValidator validator, MapLoader loader) {
        this.validator = validator != null ? validator : new MapValidator();
        this.loader = loader != null ? loader : new MapLoader(this.validator);
        createNewMap();
    }

    public MapMaker(GameMap existingMap) {
        this(new MapValidator(), new MapLoader());
        this.map = existingMap != null ? existingMap : new GameMap();
    }

    /**
     * Initializes a fresh 14x10 map with outer indestructible block borders and walkable interior.
     */
    public final void createNewMap() {
        this.map = new GameMap(GameMap.DEFAULT_WIDTH, GameMap.DEFAULT_HEIGHT);
        createDefaultBorders();
    }

    /**
     * Fills the perimeter coordinates (x=0, x=width-1, y=0, y=height-1) with Indestructible Blocks.
     */
    public void createDefaultBorders() {
        int width = map.getWidth();
        int height = map.getHeight();

        for (int x = 0; x < width; x++) {
            placeIndestructibleBlock(x, 0);
            placeIndestructibleBlock(x, height - 1);
        }
        for (int y = 0; y < height; y++) {
            placeIndestructibleBlock(0, y);
            placeIndestructibleBlock(width - 1, y);
        }
    }

    public GameMap getGameMap() {
        return map;
    }

    public void setPlayerSpawn(int x, int y) {
        Position pos = new Position(x, y);
        clearBlock(x, y);
        map.setPlayerSpawn(pos);
    }

    public void addNormalEnemySpawn(int x, int y) {
        Position pos = new Position(x, y);
        clearBlock(x, y);
        map.addNormalEnemySpawn(pos);
    }

    public void clearNormalEnemySpawns() {
        map.setNormalEnemySpawns(null);
    }

    public void setBossSpawn(int x, int y) {
        Position pos = new Position(x, y);
        clearBlock(x, y);
        map.setBossSpawn(pos);
    }

    public void setExit(int x, int y) {
        Position pos = new Position(x, y);
        clearBlock(x, y);
        map.setExitPosition(pos);
    }

    public void placeIndestructibleBlock(int x, int y) {
        Position pos = new Position(x, y);
        Tile tile = new Tile(pos, TileType.INDESTRUCTIBLE_BLOCK);
        tile.setBlock(new IndestructibleBlock(pos));
        map.setTile(x, y, tile);
    }

    public void placeDestructibleBlock(int x, int y) {
        placeDestructibleBlock(x, y, null);
    }

    public void placeDestructibleBlock(int x, int y, PowerUp hiddenPowerUp) {
        Position pos = new Position(x, y);
        Tile tile = new Tile(pos, TileType.DESTRUCTIBLE_BLOCK);
        tile.setBlock(new DestructibleBlock(pos, hiddenPowerUp));
        map.setTile(x, y, tile);
    }

    public void placeReinforcedBlock(int x, int y) {
        Position pos = new Position(x, y);
        Tile tile = new Tile(pos, TileType.REINFORCED_BLOCK);
        tile.setBlock(new ReinforcedBlock(pos));
        map.setTile(x, y, tile);
    }

    public void placeWaterTile(int x, int y) {
        Position pos = new Position(x, y);
        clearBlock(x, y);
        Tile tile = new Tile(pos, TileType.WATER);
        map.setTile(x, y, tile);
    }

    public void placeSwitch(int x, int y) {
        Position pos = new Position(x, y);
        clearBlock(x, y);
        Tile tile = new Tile(pos, TileType.SWITCH);
        map.setTile(x, y, tile);
    }

    public void placeGate(int x, int y, GateState initialState) {
        Position pos = new Position(x, y);
        clearBlock(x, y);
        TileType type = initialState == GateState.OPEN ? TileType.GATE_OPEN : TileType.GATE_CLOSED;
        Tile tile = new Tile(pos, type);
        map.setTile(x, y, tile);
    }

    public void clearBlock(int x, int y) {
        Position pos = new Position(x, y);
        Block existing = map.getBlock(pos);
        if (existing != null) {
            map.removeBlock(existing);
        }
        Tile tile = new Tile(pos, TileType.WALKABLE);
        map.setTile(x, y, tile);
    }

    /**
     * Validates the map currently being built.
     */
    public MapValidator.ValidationResult validate() {
        return validator.validate(map);
    }

    /**
     * Saves the current map design to a text file in standard format.
     */
    public void saveToFile(String filePath) throws IOException, InvalidMapException {
        saveToFile(Path.of(filePath));
    }

    /**
     * Saves the current map design to a Path.
     */
    public void saveToFile(Path path) throws IOException, InvalidMapException {
        MapValidator.ValidationResult result = validate();
        if (!result.isValid()) {
            throw new InvalidMapException("Cannot save invalid map", result.getErrors());
        }

        String rendered = map.renderToString();
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.writeString(path, rendered, StandardCharsets.UTF_8);
    }

    /**
     * Loads a map from file into this editor.
     */
    public void loadFromFile(String filePath) throws MapLoadException, InvalidMapException {
        this.map = loader.loadFromFile(filePath);
    }
}
