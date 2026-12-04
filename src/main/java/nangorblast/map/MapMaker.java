package nangorblast.map;

import nangorblast.common.InvalidMapException;
import nangorblast.common.MapLoadException;
import nangorblast.common.Position;
import nangorblast.map.block.Block;
import nangorblast.map.block.DestructibleBlock;
import nangorblast.map.block.IndestructibleBlock;
import nangorblast.map.block.ReinforcedBlock;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpType;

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
        this.map = existingMap != null ? copyMap(existingMap) : new GameMap();
    }

    /**
     * Initializes a fresh 14x10 map with outer indestructible block borders and walkable interior.
     */
    public final void createNewMap() {
        this.map = new GameMap(GameMap.DEFAULT_WIDTH, GameMap.DEFAULT_HEIGHT);
        createDefaultBorders();
    }

    /**
     * Replaces the editor map with a defensive copy of an existing GameMap.
     */
    public void loadFromMap(GameMap existingMap) {
        if (existingMap == null) {
            createNewMap();
        } else {
            this.map = copyMap(existingMap);
        }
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
        if (!map.isValidCoordinate(x, y)) return;
        Position pos = new Position(x, y);
        clearTile(x, y);
        map.setPlayerSpawn(pos);
    }

    public void addNormalEnemySpawn(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return;
        Position pos = new Position(x, y);
        clearTile(x, y);
        map.addNormalEnemySpawn(pos);
    }

    public boolean removeNormalEnemySpawn(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return false;
        return map.removeNormalEnemySpawn(new Position(x, y));
    }

    public void clearNormalEnemySpawns() {
        map.setNormalEnemySpawns(null);
    }

    public void setBossSpawn(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return;
        Position pos = new Position(x, y);
        clearTile(x, y);
        map.setBossSpawn(pos);
    }

    public void setExit(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return;
        Position previousExit = map.getExitPosition();
        if (previousExit != null && (previousExit.getX() != x || previousExit.getY() != y)) {
            Tile oldTile = map.getTile(previousExit);
            if (oldTile != null && oldTile.getType() == TileType.EXIT) {
                map.setTile(previousExit, new Tile(previousExit, TileType.WALKABLE));
            }
        }
        Position pos = new Position(x, y);
        clearTile(x, y);
        map.setExitPosition(pos);
    }

    public void placeIndestructibleBlock(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return;
        clearSpawnsAndExitAt(x, y);
        Position pos = new Position(x, y);
        Tile tile = new Tile(pos, TileType.INDESTRUCTIBLE_BLOCK);
        tile.setBlock(new IndestructibleBlock(pos));
        map.setTile(x, y, tile);
    }

    public void placeDestructibleBlock(int x, int y) {
        placeDestructibleBlock(x, y, (PowerUp) null);
    }

    public void placeDestructibleBlock(int x, int y, PowerUpType hiddenPowerUpType) {
        PowerUp hidden = hiddenPowerUpType != null ? new PowerUp(new Position(x, y), hiddenPowerUpType) : null;
        placeDestructibleBlock(x, y, hidden);
    }

    public void placeDestructibleBlock(int x, int y, PowerUp hiddenPowerUp) {
        if (!map.isValidCoordinate(x, y)) return;
        clearSpawnsAndExitAt(x, y);
        Position pos = new Position(x, y);
        if (hiddenPowerUp != null) {
            hiddenPowerUp.setPosition(pos);
        }
        Tile tile = new Tile(pos, TileType.DESTRUCTIBLE_BLOCK);
        tile.setBlock(new DestructibleBlock(pos, hiddenPowerUp));
        map.setTile(x, y, tile);
    }

    public void placeReinforcedBlock(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return;
        clearSpawnsAndExitAt(x, y);
        Position pos = new Position(x, y);
        Tile tile = new Tile(pos, TileType.REINFORCED_BLOCK);
        tile.setBlock(new ReinforcedBlock(pos));
        map.setTile(x, y, tile);
    }

    public void placeWaterTile(int x, int y) {
        placeSimpleTerrain(x, y, TileType.WATER);
    }

    public void placeSwitch(int x, int y) {
        placeSimpleTerrain(x, y, TileType.SWITCH);
    }

    public void placeGate(int x, int y, GateState initialState) {
        if (!map.isValidCoordinate(x, y)) return;
        Position pos = new Position(x, y);
        clearBlock(x, y);
        if (initialState != GateState.OPEN) {
            clearSpawnsAndExitAt(x, y);
        }
        TileType type = initialState == GateState.OPEN ? TileType.GATE_OPEN : TileType.GATE_CLOSED;
        Tile tile = new Tile(pos, type);
        map.setTile(x, y, tile);
    }

    public void placeLavaTile(int x, int y) {
        placeSimpleTerrain(x, y, TileType.LAVA);
    }

    public void placeIceTile(int x, int y) {
        placeSimpleTerrain(x, y, TileType.ICE);
    }

    public void placeLaserTile(int x, int y) {
        placeSimpleTerrain(x, y, TileType.LASER);
    }

    public void placeEnvironmentTile(int x, int y, TileType type) {
        if (type == null || !map.isValidCoordinate(x, y)) return;
        switch (type) {
            case WALKABLE -> clearTile(x, y);
            case INDESTRUCTIBLE_BLOCK -> placeIndestructibleBlock(x, y);
            case DESTRUCTIBLE_BLOCK -> placeDestructibleBlock(x, y);
            case REINFORCED_BLOCK -> placeReinforcedBlock(x, y);
            case WATER -> placeWaterTile(x, y);
            case SWITCH -> placeSwitch(x, y);
            case GATE_CLOSED -> placeGate(x, y, GateState.CLOSED);
            case GATE_OPEN -> placeGate(x, y, GateState.OPEN);
            case LAVA -> placeLavaTile(x, y);
            case ICE -> placeIceTile(x, y);
            case LASER -> placeLaserTile(x, y);
            case EXIT -> setExit(x, y);
        }
    }

    /**
     * Places a power-up at (x, y). If (x, y) holds a Destructible Block, hides the power-up inside it;
     * otherwise places it exposed on a walkable tile.
     */
    public void placePowerUp(int x, int y, PowerUpType type) {
        if (!map.isValidCoordinate(x, y)) return;
        Position pos = new Position(x, y);
        Tile tile = map.getTile(pos);
        if (tile != null && tile.hasBlock() && tile.getBlock() instanceof DestructibleBlock dBlock) {
            dBlock.setHiddenPowerUp(type == null ? null : new PowerUp(pos, type), false);
            return;
        }
        placeExposedPowerUp(x, y, type);
    }

    public void placeExposedPowerUp(int x, int y, PowerUpType type) {
        if (!map.isValidCoordinate(x, y)) return;
        if (type == null) {
            clearPowerUp(x, y);
            return;
        }
        clearSpawnsAndExitAt(x, y);
        Position pos = new Position(x, y);
        Tile tile = new Tile(pos, TileType.WALKABLE);
        tile.setPowerUp(new PowerUp(pos, type));
        map.setTile(x, y, tile);
    }

    public boolean setHiddenPowerUp(int x, int y, PowerUpType type) {
        if (!map.isValidCoordinate(x, y)) return false;
        Block block = map.getBlock(new Position(x, y));
        if (!(block instanceof DestructibleBlock dBlock)) {
            return false;
        }
        dBlock.setHiddenPowerUp(type == null ? null : new PowerUp(new Position(x, y), type), false);
        return true;
    }

    public PowerUpType getHiddenPowerUp(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return null;
        Block block = map.getBlock(new Position(x, y));
        if (block instanceof DestructibleBlock dBlock && dBlock.getHiddenPowerUp() != null) {
            return dBlock.getHiddenPowerUp().getType();
        }
        return null;
    }

    public void clearPowerUp(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return;
        Position pos = new Position(x, y);
        Tile tile = map.getTile(pos);
        if (tile != null) {
            tile.setPowerUp(null);
            if (tile.getBlock() instanceof DestructibleBlock dBlock) {
                dBlock.setHiddenPowerUp(null, false);
            }
        }
    }

    /**
     * Clears tile content (blocks, power-ups, environment tiles) and resets to WALKABLE,
     * preserving spawns/exit at (x, y).
     */
    public void clearBlock(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return;
        Position pos = new Position(x, y);
        Block existing = map.getBlock(pos);
        if (existing != null) {
            map.removeBlock(existing);
        }
        Tile tile = new Tile(pos, TileType.WALKABLE);
        map.setTile(x, y, tile);
    }

    /**
     * Completely clears tile content, power-ups, spawns, and exit at (x, y) back to empty WALKABLE.
     */
    public void clearTile(int x, int y) {
        if (!map.isValidCoordinate(x, y)) return;
        clearSpawnsAndExitAt(x, y);
        clearBlock(x, y);
    }

    private void placeSimpleTerrain(int x, int y, TileType type) {
        if (!map.isValidCoordinate(x, y)) return;
        Position pos = new Position(x, y);
        clearBlock(x, y);
        if (pos.equals(map.getExitPosition())) {
            map.setExitPosition(null);
        }
        map.setTile(x, y, new Tile(pos, type));
    }

    private void clearSpawnsAndExitAt(int x, int y) {
        Position pos = new Position(x, y);
        if (pos.equals(map.getPlayerSpawn())) {
            map.setPlayerSpawn(null);
        }
        map.removeNormalEnemySpawn(pos);
        if (pos.equals(map.getBossSpawn())) {
            map.setBossSpawn(null);
        }
        if (pos.equals(map.getExitPosition())) {
            map.setExitPosition(null);
        }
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

    /**
     * Loads a map from Path into this editor.
     */
    public void loadFromFile(Path path) throws MapLoadException, InvalidMapException {
        this.map = loader.loadFromFile(path);
    }

    private static GameMap copyMap(GameMap source) {
        GameMap copy = new GameMap(source.getWidth(), source.getHeight());
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                Position pos = new Position(x, y);
                Tile srcTile = source.getTile(pos);
                if (srcTile == null) {
                    continue;
                }
                Tile newTile = new Tile(pos, srcTile.getType());
                if (srcTile.hasBlock()) {
                    Block srcBlock = srcTile.getBlock();
                    if (srcBlock instanceof IndestructibleBlock) {
                        newTile.setBlock(new IndestructibleBlock(pos));
                    } else if (srcBlock instanceof ReinforcedBlock) {
                        newTile.setBlock(new ReinforcedBlock(pos));
                    } else if (srcBlock instanceof DestructibleBlock dBlock) {
                        PowerUp hidden = dBlock.getHiddenPowerUp() != null
                                ? new PowerUp(pos, dBlock.getHiddenPowerUp().getType())
                                : null;
                        DestructibleBlock copiedBlock = new DestructibleBlock(pos, hidden);
                        if (hidden != null) {
                            copiedBlock.setHiddenPowerUp(hidden, dBlock.isAutoAssignedPowerUp());
                        }
                        newTile.setBlock(copiedBlock);
                    }
                }
                if (srcTile.hasPowerUp()) {
                    newTile.setPowerUp(new PowerUp(pos, srcTile.getPowerUp().getType()));
                }
                copy.setTile(pos, newTile);
            }
        }
        copy.setPlayerSpawn(source.getPlayerSpawn());
        for (Position ep : source.getNormalEnemySpawns()) {
            copy.addNormalEnemySpawn(ep);
        }
        copy.setBossSpawn(source.getBossSpawn());
        if (source.getExitPosition() != null) {
            copy.setExitPosition(source.getExitPosition());
        }
        return copy;
    }
}
