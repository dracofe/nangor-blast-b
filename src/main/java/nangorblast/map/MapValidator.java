package nangorblast.map;

import nangorblast.common.Direction;
import nangorblast.common.InvalidMapException;
import nangorblast.common.Position;
import nangorblast.map.block.IndestructibleBlock;

import java.util.*;

/**
 * Validates map configuration according to F00.3.
 * Checks dimensions, spawn counts, uniqueness, walkability, and reachability.
 */
public class MapValidator {

    public static final int REQUIRED_WIDTH = 14;
    public static final int REQUIRED_HEIGHT = 10;
    public static final int REQUIRED_NORMAL_ENEMY_COUNT = 5;

    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;

        public ValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors != null ? Collections.unmodifiableList(errors) : Collections.emptyList();
        }

        public boolean isValid() {
            return valid;
        }

        public List<String> getErrors() {
            return errors;
        }

        @Override
        public String toString() {
            return valid ? "Map is valid" : "Map validation failed: " + String.join("; ", errors);
        }
    }

    /**
     * Validates a GameMap instance against all specification rules.
     * @return a ValidationResult containing success status and any error messages.
     */
    public ValidationResult validate(GameMap map) {
        List<String> errors = new ArrayList<>();

        if (map == null) {
            errors.add("Map cannot be null");
            return new ValidationResult(false, errors);
        }

        // Rule 1: Size 14 x 10
        if (map.getWidth() != REQUIRED_WIDTH || map.getHeight() != REQUIRED_HEIGHT) {
            errors.add(String.format("Invalid map dimensions: %dx%d. Expected %dx%d.",
                    map.getWidth(), map.getHeight(), REQUIRED_WIDTH, REQUIRED_HEIGHT));
        }

        Position playerSpawn = map.getPlayerSpawn();
        List<Position> enemySpawns = map.getNormalEnemySpawns();
        Position bossSpawn = map.getBossSpawn();
        Position exitPos = map.getExitPosition();

        // Rule 2 & 3: Exactly 1 Player, 5 Normal Enemies, 1 Boss, 1 Exit
        if (playerSpawn == null) {
            errors.add("Map is missing Player spawn position");
        } else if (!map.isValidCoordinate(playerSpawn)) {
            errors.add("Player spawn is outside map boundaries: " + playerSpawn);
        }

        if (enemySpawns == null || enemySpawns.size() != REQUIRED_NORMAL_ENEMY_COUNT) {
            int count = enemySpawns == null ? 0 : enemySpawns.size();
            errors.add(String.format("Map must have exactly %d Normal Enemy spawns, but found %d",
                    REQUIRED_NORMAL_ENEMY_COUNT, count));
        } else {
            for (int i = 0; i < enemySpawns.size(); i++) {
                Position ep = enemySpawns.get(i);
                if (ep == null || !map.isValidCoordinate(ep)) {
                    errors.add("Normal enemy spawn " + (i + 1) + " is outside map boundaries: " + ep);
                }
            }
        }

        if (bossSpawn == null) {
            errors.add("Map is missing Boss spawn position");
        } else if (!map.isValidCoordinate(bossSpawn)) {
            errors.add("Boss spawn is outside map boundaries: " + bossSpawn);
        }

        if (exitPos == null) {
            errors.add("Map is missing Exit position");
        } else if (!map.isValidCoordinate(exitPos)) {
            errors.add("Exit position is outside map boundaries: " + exitPos);
        }

        // Rule 4: Spawns must be on walkable terrain and not overlap
        Set<Position> occupiedSpawns = new HashSet<>();

        if (playerSpawn != null && map.isValidCoordinate(playerSpawn)) {
            occupiedSpawns.add(playerSpawn);
            if (isIndestructibleBlockTile(map, playerSpawn)) {
                errors.add("Player spawn cannot be placed on an Indestructible Block: " + playerSpawn);
            }
        }

        if (enemySpawns != null) {
            for (Position ep : enemySpawns) {
                if (ep != null && map.isValidCoordinate(ep)) {
                    if (!occupiedSpawns.add(ep)) {
                        errors.add("Overlapping spawn position detected at: " + ep);
                    }
                    if (isIndestructibleBlockTile(map, ep)) {
                        errors.add("Enemy spawn cannot be placed on an Indestructible Block: " + ep);
                    }
                }
            }
        }

        if (bossSpawn != null && map.isValidCoordinate(bossSpawn)) {
            if (!occupiedSpawns.add(bossSpawn)) {
                errors.add("Boss spawn overlaps with another spawn position at: " + bossSpawn);
            }
            if (isIndestructibleBlockTile(map, bossSpawn)) {
                errors.add("Boss spawn cannot be placed on an Indestructible Block: " + bossSpawn);
            }
        }

        if (exitPos != null && map.isValidCoordinate(exitPos)) {
            if (!occupiedSpawns.add(exitPos)) {
                errors.add("Exit position overlaps with a spawn position at: " + exitPos);
            }
            if (isIndestructibleBlockTile(map, exitPos)) {
                errors.add("Exit cannot be placed on an Indestructible Block: " + exitPos);
            }
        }

        // Rule 5 & 6: Path from Player to Boss and Exit must exist (considering destructible blocks & mechanisms)
        if (playerSpawn != null && bossSpawn != null && exitPos != null && errors.isEmpty()) {
            boolean canReachBoss = isPathPossible(map, playerSpawn, bossSpawn);
            if (!canReachBoss) {
                errors.add("No traversable path exists from Player spawn " + playerSpawn + " to Boss spawn " + bossSpawn);
            }

            boolean canReachExit = isPathPossible(map, playerSpawn, exitPos);
            if (!canReachExit) {
                errors.add("No traversable path exists from Player spawn " + playerSpawn + " to Exit " + exitPos);
            }
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Validates the map and throws InvalidMapException if any rule is violated.
     */
    public void validateOrThrow(GameMap map) throws InvalidMapException {
        ValidationResult result = validate(map);
        if (!result.isValid()) {
            throw new InvalidMapException("Map validation failed", result.getErrors());
        }
    }

    private boolean isIndestructibleBlockTile(GameMap map, Position pos) {
        Tile tile = map.getTile(pos);
        if (tile == null) return false;
        return tile.getType() == TileType.INDESTRUCTIBLE_BLOCK ||
                (tile.getBlock() instanceof IndestructibleBlock && tile.getBlock().isActive());
    }

    /**
     * Breadth-first search determining if a destination position is reachable by the player.
     * Takes into account that destructible blocks, reinforced blocks, and gates with reachable switches
     * can be cleared/opened during gameplay.
     */
    public boolean isPathPossible(GameMap map, Position start, Position target) {
        if (start.equals(target)) {
            return true;
        }

        Queue<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();
        boolean switchFound = false;

        queue.add(start);
        visited.add(start);

        // First pass: traverse all reachable tiles. If a switch is reached, gates become passable.
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(target)) {
                return true;
            }

            Tile currentTile = map.getTile(current);
            if (currentTile != null && currentTile.getType() == TileType.SWITCH) {
                switchFound = true;
            }

            for (Direction dir : Direction.values()) {
                Position neighbor = current.move(dir);
                if (map.isValidCoordinate(neighbor) && !visited.contains(neighbor)) {
                    if (isPassableInGame(map, neighbor, switchFound)) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }

        // If a switch was discovered, re-run or continue to explore paths unlocked by gates
        if (switchFound) {
            Queue<Position> gateQueue = new ArrayDeque<>(visited);
            while (!gateQueue.isEmpty()) {
                Position current = gateQueue.poll();
                if (current.equals(target)) {
                    return true;
                }

                for (Direction dir : Direction.values()) {
                    Position neighbor = current.move(dir);
                    if (map.isValidCoordinate(neighbor) && !visited.contains(neighbor)) {
                        if (isPassableInGame(map, neighbor, true)) {
                            visited.add(neighbor);
                            gateQueue.add(neighbor);
                        }
                    }
                }
            }
        }

        return visited.contains(target);
    }

    private boolean isPassableInGame(GameMap map, Position pos, boolean gatesOpenable) {
        Tile tile = map.getTile(pos);
        if (tile == null) {
            return false;
        }

        // Indestructible blocks can NEVER be passed
        if (tile.getType() == TileType.INDESTRUCTIBLE_BLOCK ||
                (tile.getBlock() instanceof IndestructibleBlock && tile.getBlock().isActive())) {
            return false;
        }

        // Gates: passable if open or openable via switch
        if (tile.isGate()) {
            return gatesOpenable || tile.getGateState() == GateState.OPEN;
        }

        // Destructible blocks, reinforced blocks, water, switch, ice, lava, exit, walkable are all passable
        return true;
    }
}
