package nangorblast.map;

import nangorblast.common.InvalidMapException;
import nangorblast.common.MapLoadException;
import nangorblast.common.Position;
import nangorblast.map.block.DestructibleBlock;
import nangorblast.map.block.IndestructibleBlock;
import nangorblast.map.block.ReinforcedBlock;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpType;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads map configurations from files, streams, or strings (F07).
 * Parses symbols, configures blocks, spawns, and mechanisms, ensures the guaranteed Remote Detonator,
 * and validates the resulting map using MapValidator.
 */
public class MapLoader {
    private final MapValidator validator;

    public MapLoader() {
        this(new MapValidator());
    }

    public MapLoader(MapValidator validator) {
        this.validator = validator != null ? validator : new MapValidator();
    }

    /**
     * Loads and validates a map from a file path.
     */
    public GameMap loadFromFile(String filePath) throws MapLoadException, InvalidMapException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new MapLoadException("File path cannot be null or empty");
        }
        return loadFromFile(Path.of(filePath));
    }

    /**
     * Loads and validates a map from a Path.
     */
    public GameMap loadFromFile(Path path) throws MapLoadException, InvalidMapException {
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            return loadFromLines(lines);
        } catch (IOException e) {
            throw new MapLoadException("Failed to read map file from: " + path, e);
        }
    }

    /**
     * Loads and validates a map from an InputStream.
     */
    public GameMap loadFromStream(InputStream inputStream) throws MapLoadException, InvalidMapException {
        if (inputStream == null) {
            throw new MapLoadException("InputStream cannot be null");
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
            return loadFromLines(lines);
        } catch (IOException e) {
            throw new MapLoadException("Failed to read map from InputStream", e);
        }
    }

    /**
     * Loads and validates a map from a raw text string containing newline characters.
     */
    public GameMap loadFromString(String mapText) throws MapLoadException, InvalidMapException {
        if (mapText == null) {
            throw new MapLoadException("Map string cannot be null");
        }
        String[] lines = mapText.split("\\r?\\n");
        return loadFromLines(List.of(lines));
    }

    /**
     * Loads and validates a map from a list of row strings.
     */
    public GameMap loadFromLines(List<String> rawLines) throws MapLoadException, InvalidMapException {
        if (rawLines == null || rawLines.isEmpty()) {
            throw new MapLoadException("Map content is empty");
        }

        // Extract hidden-powerup metadata comments and filter out empty/comment lines
        List<String> lines = new ArrayList<>();
        Map<Position, PowerUpType> hiddenPowerUps = new LinkedHashMap<>();
        for (String rawLine : rawLines) {
            String trimmed = rawLine.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.startsWith(";")) {
                parseCommentMetadata(trimmed, hiddenPowerUps);
                continue;
            }
            if (trimmed.startsWith("//")) {
                continue;
            }
            lines.add(trimmed);
        }

        if (lines.size() != GameMap.DEFAULT_HEIGHT) {
            throw new MapLoadException(String.format("Invalid map height: %d lines found, expected %d",
                    lines.size(), GameMap.DEFAULT_HEIGHT));
        }

        GameMap map = new GameMap(GameMap.DEFAULT_WIDTH, GameMap.DEFAULT_HEIGHT);
        List<DestructibleBlock> destructibleBlocks = new ArrayList<>();
        int playerSpawnCount = 0;
        int bossSpawnCount = 0;
        int exitCount = 0;

        for (int y = 0; y < lines.size(); y++) {
            String row = lines.get(y);
            if (row.length() != GameMap.DEFAULT_WIDTH) {
                throw new MapLoadException(String.format("Row %d has invalid length %d, expected %d",
                        y + 1, row.length(), GameMap.DEFAULT_WIDTH));
            }

            for (int x = 0; x < row.length(); x++) {
                char symbol = row.charAt(x);
                Position pos = new Position(x, y);
                if (symbol == 'P') {
                    playerSpawnCount++;
                } else if (symbol == 'B') {
                    bossSpawnCount++;
                } else if (symbol == 'X') {
                    exitCount++;
                }

                parseSymbol(symbol, pos, map, destructibleBlocks);
            }
        }

        applyHiddenPowerUps(map, hiddenPowerUps);

        // Guarantee at least one Remote Detonator in Destructible Blocks (Spec 866)
        ensureGuaranteedRemoteDetonator(map, destructibleBlocks);

        // Validate the loaded map and include duplicate single-entity symbol errors
        List<String> errors = new ArrayList<>();
        if (playerSpawnCount > 1) {
            errors.add("Map must have exactly 1 Player spawn, but found " + playerSpawnCount);
        }
        if (bossSpawnCount > 1) {
            errors.add("Map must have exactly 1 Boss spawn, but found " + bossSpawnCount);
        }
        if (exitCount > 1) {
            errors.add("Map must have exactly 1 Exit, but found " + exitCount);
        }

        MapValidator.ValidationResult result = validator.validate(map);
        errors.addAll(result.getErrors());
        if (!errors.isEmpty()) {
            throw new InvalidMapException("Map validation failed", errors);
        }

        return map;
    }

    private void parseCommentMetadata(String commentLine, Map<Position, PowerUpType> hiddenPowerUps)
            throws MapLoadException {
        String body = commentLine.substring(1).trim();
        if (!body.startsWith("hidden-powerup")) {
            return;
        }
        String spec = body.substring("hidden-powerup".length()).trim();
        String[] parts = spec.split("=", 2);
        if (parts.length != 2 || parts[1].trim().length() != 1) {
            throw new MapLoadException("Invalid hidden-powerup metadata: " + commentLine);
        }
        String[] coords = parts[0].trim().split(",", 2);
        if (coords.length != 2) {
            throw new MapLoadException("Invalid hidden-powerup coordinates: " + commentLine);
        }
        try {
            int x = Integer.parseInt(coords[0].trim());
            int y = Integer.parseInt(coords[1].trim());
            PowerUpType type = PowerUpType.fromSymbol(parts[1].trim().charAt(0));
            if (x < 0 || x >= GameMap.DEFAULT_WIDTH || y < 0 || y >= GameMap.DEFAULT_HEIGHT || type == null) {
                throw new MapLoadException("Invalid hidden-powerup entry: " + commentLine);
            }
            hiddenPowerUps.put(new Position(x, y), type);
        } catch (NumberFormatException e) {
            throw new MapLoadException("Invalid hidden-powerup coordinates: " + commentLine, e);
        }
    }

    private void applyHiddenPowerUps(GameMap map, Map<Position, PowerUpType> hiddenPowerUps)
            throws MapLoadException {
        for (Map.Entry<Position, PowerUpType> entry : hiddenPowerUps.entrySet()) {
            Position pos = entry.getKey();
            if (!(map.getBlock(pos) instanceof DestructibleBlock dBlock)) {
                throw new MapLoadException("Hidden power-up at " + pos + " requires a Destructible Block ('D')");
            }
            dBlock.setHiddenPowerUp(new PowerUp(pos, entry.getValue()), false);
        }
    }

    private void parseSymbol(char symbol, Position pos, GameMap map, List<DestructibleBlock> destructibleBlocks) {
        Tile tile;

        switch (symbol) {
            case '#': // Indestructible block
                tile = new Tile(pos, TileType.INDESTRUCTIBLE_BLOCK);
                IndestructibleBlock indBlock = new IndestructibleBlock(pos);
                tile.setBlock(indBlock);
                map.setTile(pos, tile);
                break;

            case 'D': // Destructible block
                tile = new Tile(pos, TileType.DESTRUCTIBLE_BLOCK);
                DestructibleBlock dBlock = new DestructibleBlock(pos);
                tile.setBlock(dBlock);
                map.setTile(pos, tile);
                destructibleBlocks.add(dBlock);
                break;

            case 'R': // Reinforced block
                tile = new Tile(pos, TileType.REINFORCED_BLOCK);
                ReinforcedBlock rBlock = new ReinforcedBlock(pos);
                tile.setBlock(rBlock);
                map.setTile(pos, tile);
                break;

            case '.': // Walkable space
                tile = new Tile(pos, TileType.WALKABLE);
                map.setTile(pos, tile);
                break;

            case 'P': // Player spawn
                tile = new Tile(pos, TileType.WALKABLE);
                map.setTile(pos, tile);
                map.setPlayerSpawn(pos);
                break;

            case 'E': // Normal enemy spawn
                tile = new Tile(pos, TileType.WALKABLE);
                map.setTile(pos, tile);
                map.addNormalEnemySpawn(pos);
                break;

            case 'B': // Boss spawn
                tile = new Tile(pos, TileType.WALKABLE);
                map.setTile(pos, tile);
                map.setBossSpawn(pos);
                break;

            case 'X': // Exit
                tile = new Tile(pos, TileType.EXIT);
                map.setTile(pos, tile);
                map.setExitPosition(pos);
                break;

            case 'W': // Water tile
                tile = new Tile(pos, TileType.WATER);
                map.setTile(pos, tile);
                break;

            case 'S': // Switch
                tile = new Tile(pos, TileType.SWITCH);
                map.setTile(pos, tile);
                break;

            case 'G': // Gate CLOSED
                tile = new Tile(pos, TileType.GATE_CLOSED);
                map.setTile(pos, tile);
                break;

            case 'g': // Gate OPEN
                tile = new Tile(pos, TileType.GATE_OPEN);
                map.setTile(pos, tile);
                break;

            case 'H': // Lava tile
                tile = new Tile(pos, TileType.LAVA);
                map.setTile(pos, tile);
                break;

            case 'I': // Ice tile
                tile = new Tile(pos, TileType.ICE);
                map.setTile(pos, tile);
                break;

            case 'L': // Laser trap
                tile = new Tile(pos, TileType.LASER);
                map.setTile(pos, tile);
                break;

            default:
                PowerUpType powerUpType = PowerUpType.fromSymbol(symbol);
                if (powerUpType != null) {
                    tile = new Tile(pos, TileType.WALKABLE);
                    tile.setPowerUp(new PowerUp(pos, powerUpType));
                    map.setTile(pos, tile);
                } else {
                    throw new MapLoadException(String.format("Unknown map symbol '%c' at position %s", symbol, pos));
                }
                break;
        }
    }

    private void ensureGuaranteedRemoteDetonator(GameMap map, List<DestructibleBlock> destructibleBlocks) {
        // Check if any exposed Remote Detonator already exists on the map
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Tile tile = map.getTile(x, y);
                if (tile != null && tile.hasPowerUp()
                        && tile.getPowerUp().getType() == PowerUpType.REMOTE_DETONATOR) {
                    return;
                }
            }
        }

        if (destructibleBlocks.isEmpty()) {
            return;
        }

        // Check if any block already has a guaranteed Remote Detonator
        for (DestructibleBlock block : destructibleBlocks) {
            if (block.getHiddenPowerUp() != null &&
                    block.getHiddenPowerUp().getType() == PowerUpType.REMOTE_DETONATOR) {
                return;
            }
        }

        // Assign Remote Detonator to the first reachable destructible block (or first available)
        DestructibleBlock targetBlock = destructibleBlocks.get(0);
        Position playerSpawn = map.getPlayerSpawn();
        if (playerSpawn != null) {
            for (DestructibleBlock candidate : destructibleBlocks) {
                if (validator.isPathPossible(map, playerSpawn, candidate.getPosition())) {
                    targetBlock = candidate;
                    break;
                }
            }
        }
        targetBlock.setHiddenPowerUp(new PowerUp(targetBlock.getPosition(), PowerUpType.REMOTE_DETONATOR), true);
    }
}
