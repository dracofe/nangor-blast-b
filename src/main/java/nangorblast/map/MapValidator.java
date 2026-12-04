package nangorblast.map;

import nangorblast.bomb.Explosion;
import nangorblast.bomb.NormalBomb;
import nangorblast.bomb.PumpedBomb;
import nangorblast.common.Direction;
import nangorblast.common.InvalidMapException;
import nangorblast.common.Position;
import nangorblast.map.block.DestructibleBlock;
import nangorblast.map.block.IndestructibleBlock;
import nangorblast.map.block.ReinforcedBlock;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUpType;

import java.util.*;

/**
 * Validates map configuration according to F00.3 and B03 Map Maker rules.
 * Checks dimensions, spawn counts, uniqueness, walkability, Remote Detonator obtainability,
 * and deterministic reachability/solvability within the 300-second time limit.
 */
public class MapValidator {

    public static final int REQUIRED_WIDTH = 14;
    public static final int REQUIRED_HEIGHT = 10;
    public static final int REQUIRED_NORMAL_ENEMY_COUNT = 5;
    public static final double MAX_TIME_SECONDS = 300.0;

    static final double MOVE_COST_NORMAL = 1.0 / Player.DEFAULT_SPEED;
    static final double MOVE_COST_WATER = 1.0 / (Player.DEFAULT_SPEED * 0.5);
    static final double BOMB_DODGE_OVERHEAD = 2.0 * MOVE_COST_NORMAL;
    static final double CLEAR_COST_DESTRUCTIBLE = NormalBomb.FUSE_SEC + Explosion.DURATION_SEC + BOMB_DODGE_OVERHEAD;
    static final double CLEAR_COST_REINFORCED = PumpedBomb.FUSE_SEC + Explosion.DURATION_SEC + BOMB_DODGE_OVERHEAD;
    static final double MIN_BOSS_COMBAT_SECONDS = 35.0;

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
     * Validates a GameMap instance against all specification and Map Maker rules.
     *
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
            errors.add("Map is missing Player spawn ('P')");
        } else if (!map.isValidCoordinate(playerSpawn)) {
            errors.add("Player spawn is outside map boundaries: " + playerSpawn);
        }

        if (enemySpawns == null || enemySpawns.size() != REQUIRED_NORMAL_ENEMY_COUNT) {
            int count = enemySpawns == null ? 0 : enemySpawns.size();
            errors.add(String.format("Map must have exactly %d Normal Enemy spawns ('E'), but found %d",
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
            errors.add("Map is missing Boss spawn ('B')");
        } else if (!map.isValidCoordinate(bossSpawn)) {
            errors.add("Boss spawn is outside map boundaries: " + bossSpawn);
        }

        if (exitPos == null) {
            errors.add("Map is missing Exit position ('X')");
        } else if (!map.isValidCoordinate(exitPos)) {
            errors.add("Exit position is outside map boundaries: " + exitPos);
        }

        // Rule 4: P, E, B must be on walkable tiles and P, E, B, X must not overlap
        Set<Position> occupiedSpawns = new HashSet<>();

        if (playerSpawn != null && map.isValidCoordinate(playerSpawn)) {
            occupiedSpawns.add(playerSpawn);
            if (!isSpawnWalkable(map, playerSpawn)) {
                errors.add("Player spawn must be placed on a walkable tile: " + playerSpawn);
            }
        }

        if (enemySpawns != null) {
            for (Position ep : enemySpawns) {
                if (ep != null && map.isValidCoordinate(ep)) {
                    if (!occupiedSpawns.add(ep)) {
                        errors.add("Overlapping spawn position detected at: " + ep);
                    }
                    if (!isSpawnWalkable(map, ep)) {
                        errors.add("Enemy spawn must be placed on a walkable tile: " + ep);
                    }
                }
            }
        }

        if (bossSpawn != null && map.isValidCoordinate(bossSpawn)) {
            if (!occupiedSpawns.add(bossSpawn)) {
                errors.add("Boss spawn overlaps with another spawn position at: " + bossSpawn);
            }
            if (!isSpawnWalkable(map, bossSpawn)) {
                errors.add("Boss spawn must be placed on a walkable tile: " + bossSpawn);
            }
        }

        if (exitPos != null && map.isValidCoordinate(exitPos)) {
            if (!occupiedSpawns.add(exitPos)) {
                errors.add("Exit position overlaps with a spawn position at: " + exitPos);
            }
            if (!isExitTileValid(map, exitPos)) {
                errors.add("Exit cannot be placed on a blocked or indestructible tile: " + exitPos);
            }
        }

        // Rule 5: At least 1 Remote Detonator ('r') must exist on the map (exposed or hidden in D)
        List<Position> remoteDetonatorPositions = findRemoteDetonatorPositions(map);
        if (remoteDetonatorPositions.isEmpty()) {
            errors.add("Map must include at least 1 Remote Detonator ('r') on a walkable tile or hidden in a Destructible Block");
        }

        // Rule 6: Deterministic reachability & 300s solvability (P -> r, E's, B, X)
        if (playerSpawn != null && bossSpawn != null && exitPos != null && errors.isEmpty()) {
            validateReachabilityAndSolvability(map, playerSpawn, enemySpawns, bossSpawn, exitPos,
                    remoteDetonatorPositions, errors);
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

    private boolean isSpawnWalkable(GameMap map, Position pos) {
        Tile tile = map.getTile(pos);
        return tile != null && tile.isWalkable();
    }

    private boolean isExitTileValid(GameMap map, Position pos) {
        Tile tile = map.getTile(pos);
        if (tile == null) {
            return false;
        }
        return !tile.hasBlock()
                && tile.getType() != TileType.INDESTRUCTIBLE_BLOCK
                && !(tile.isGate() && tile.getGateState() == GateState.CLOSED);
    }

    private List<Position> findRemoteDetonatorPositions(GameMap map) {
        List<Position> positions = new ArrayList<>();
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Tile tile = map.getTile(x, y);
                if (tile == null) {
                    continue;
                }
                if (tile.hasPowerUp() && tile.getPowerUp().getType() == PowerUpType.REMOTE_DETONATOR
                        && !tile.hasBlock() && tile.getType() != TileType.INDESTRUCTIBLE_BLOCK) {
                    positions.add(tile.getPosition());
                } else if (tile.hasBlock() && tile.getBlock() instanceof DestructibleBlock dBlock
                        && dBlock.getHiddenPowerUp() != null
                        && dBlock.getHiddenPowerUp().getType() == PowerUpType.REMOTE_DETONATOR) {
                    positions.add(tile.getPosition());
                }
            }
        }
        return positions;
    }

    private void validateReachabilityAndSolvability(
            GameMap map,
            Position playerSpawn,
            List<Position> enemySpawns,
            Position bossSpawn,
            Position exitPos,
            List<Position> remotePositions,
            List<String> errors) {

        SearchTable fromPlayer = runDijkstra(map, playerSpawn, false);

        // Check Remote Detonator reachability
        List<Position> reachableRemotes = new ArrayList<>();
        for (Position rp : remotePositions) {
            if (fromPlayer.isReachable(rp)) {
                reachableRemotes.add(rp);
            }
        }
        if (reachableRemotes.isEmpty()) {
            errors.add("No obtainable path exists from Player spawn " + playerSpawn + " to any Remote Detonator ('r')");
        }

        // Check all 5 Normal Enemies are reachable
        if (enemySpawns != null) {
            for (Position ep : enemySpawns) {
                if (!fromPlayer.isReachable(ep)) {
                    errors.add("No traversable path exists from Player spawn " + playerSpawn + " to Normal Enemy spawn " + ep);
                }
            }
        }

        boolean bossReachable = fromPlayer.isReachable(bossSpawn);
        if (!bossReachable) {
            errors.add("No traversable path exists from Player spawn " + playerSpawn + " to Boss spawn " + bossSpawn);
        }

        boolean exitReachable = fromPlayer.isReachable(exitPos);
        if (!exitReachable) {
            errors.add("No traversable path exists from Player spawn " + playerSpawn + " to Exit " + exitPos);
        }

        if (!bossReachable || !exitReachable || reachableRemotes.isEmpty()) {
            return;
        }

        // Compute minimum deterministic route time covering P -> {r, B} -> X without double-counting cleared blocks
        double bestTourTime = Double.POSITIVE_INFINITY;
        boolean sequentialPathExists = false;

        for (Position rp : reachableRemotes) {
            // Tour A: P -> r -> B -> X
            double tourA = computeTourTime(map, fromPlayer, rp, bossSpawn, exitPos);
            if (Double.isFinite(tourA)) {
                sequentialPathExists = true;
                bestTourTime = Math.min(bestTourTime, tourA);
            }

            // Tour B: P -> B -> r -> X
            double tourB = computeTourTime(map, fromPlayer, bossSpawn, rp, exitPos);
            if (Double.isFinite(tourB)) {
                sequentialPathExists = true;
                bestTourTime = Math.min(bestTourTime, tourB);
            }
        }

        if (!sequentialPathExists) {
            errors.add("No valid sequential path exists from Player spawn " + playerSpawn
                    + " through Remote Detonator and Boss " + bossSpawn + " to Exit " + exitPos
                    + " given gate/switch mechanics");
        } else {
            double totalEstimatedTime = bestTourTime + MIN_BOSS_COMBAT_SECONDS;
            if (totalEstimatedTime > MAX_TIME_SECONDS) {
                errors.add(String.format(Locale.US,
                        "Map is not solvable within %.0f seconds (minimum estimated time: %.1fs)",
                        MAX_TIME_SECONDS, totalEstimatedTime));
            }
        }
    }

    private double computeTourTime(GameMap map, SearchTable fromStart, Position firstTarget,
                                   Position secondTarget, Position thirdTarget) {
        double best = Double.POSITIVE_INFINITY;
        for (int g1 = 0; g1 <= 1; g1++) {
            PathResult leg1 = fromStart.getPath(firstTarget, g1 == 1);
            if (leg1 == null) {
                continue;
            }
            SearchTable fromFirst = runDijkstra(map, firstTarget, g1 == 1);
            for (int g2 = 0; g2 <= 1; g2++) {
                PathResult leg2 = fromFirst.getPath(secondTarget, g2 == 1);
                if (leg2 == null) {
                    continue;
                }
                SearchTable fromSecond = runDijkstra(map, secondTarget, g2 == 1);
                PathResult leg3 = fromSecond.getBestPath(thirdTarget);
                if (leg3 == null) {
                    continue;
                }
                double moveSum = leg1.moveTime + leg2.moveTime + leg3.moveTime;
                Set<Position> uniqueClearedBlocks = new HashSet<>(leg1.clearedBlocks);
                uniqueClearedBlocks.addAll(leg2.clearedBlocks);
                uniqueClearedBlocks.addAll(leg3.clearedBlocks);
                double clearSum = 0.0;
                for (Position blockPos : uniqueClearedBlocks) {
                    clearSum += blockClearCost(map, blockPos);
                }
                best = Math.min(best, moveSum + clearSum);
            }
        }
        return best;
    }

    /**
     * Deterministic graph search determining if a destination position is reachable by the player
     * within the 300-second time limit, considering destructible/reinforced blocks, water, and gates/switches.
     */
    public boolean isPathPossible(GameMap map, Position start, Position target) {
        if (map == null || start == null || target == null) {
            return false;
        }
        if (!map.isValidCoordinate(start) || !map.isValidCoordinate(target)) {
            return false;
        }
        if (start.equals(target)) {
            return true;
        }
        SearchTable table = runDijkstra(map, start, false);
        PathResult best = table.getBestPath(target);
        return best != null && best.totalTime <= MAX_TIME_SECONDS;
    }

    private SearchTable runDijkstra(GameMap map, Position start, boolean initialGatesOpen) {
        int width = map.getWidth();
        int height = map.getHeight();
        double[][][] dist = new double[height][width][2];
        double[][][] moveDist = new double[height][width][2];
        int[][][] prevX = new int[height][width][2];
        int[][][] prevY = new int[height][width][2];
        int[][][] prevG = new int[height][width][2];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Arrays.fill(dist[y][x], Double.POSITIVE_INFINITY);
                Arrays.fill(moveDist[y][x], Double.POSITIVE_INFINITY);
                Arrays.fill(prevX[y][x], -1);
                Arrays.fill(prevY[y][x], -1);
                Arrays.fill(prevG[y][x], -1);
            }
        }

        int startG = initialGatesOpen ? 1 : 0;
        dist[start.getY()][start.getX()][startG] = 0.0;
        moveDist[start.getY()][start.getX()][startG] = 0.0;

        PriorityQueue<StateNode> pq = new PriorityQueue<>(Comparator.comparingDouble(n -> n.cost));
        pq.add(new StateNode(start.getX(), start.getY(), startG, 0.0));

        while (!pq.isEmpty()) {
            StateNode cur = pq.poll();
            if (cur.cost > dist[cur.y][cur.x][cur.g] + 1e-9) {
                continue;
            }

            Tile currentTile = map.getTile(cur.x, cur.y);
            double stepMoveCost = (currentTile != null && currentTile.getType() == TileType.WATER)
                    ? MOVE_COST_WATER
                    : MOVE_COST_NORMAL;

            for (Direction dir : Direction.values()) {
                int nx = cur.x + dir.getDx();
                int ny = cur.y + dir.getDy();
                if (!map.isValidCoordinate(nx, ny)) {
                    continue;
                }
                Tile nextTile = map.getTile(nx, ny);
                if (!isPassableInGame(nextTile, cur.g == 1)) {
                    continue;
                }

                double clearCost = blockClearCost(nextTile);
                int nextG = (nextTile.getType() == TileType.SWITCH) ? (1 - cur.g) : cur.g;
                double nextCost = cur.cost + stepMoveCost + clearCost;
                double nextMoveCost = moveDist[cur.y][cur.x][cur.g] + stepMoveCost;

                if (nextCost + 1e-9 < dist[ny][nx][nextG]) {
                    dist[ny][nx][nextG] = nextCost;
                    moveDist[ny][nx][nextG] = nextMoveCost;
                    prevX[ny][nx][nextG] = cur.x;
                    prevY[ny][nx][nextG] = cur.y;
                    prevG[ny][nx][nextG] = cur.g;
                    pq.add(new StateNode(nx, ny, nextG, nextCost));
                }
            }
        }

        return new SearchTable(map, start, dist, moveDist, prevX, prevY, prevG);
    }

    private boolean isPassableInGame(Tile tile, boolean gatesOpen) {
        if (tile == null) {
            return false;
        }
        if (tile.getType() == TileType.INDESTRUCTIBLE_BLOCK
                || (tile.getBlock() instanceof IndestructibleBlock && tile.getBlock().isActive())) {
            return false;
        }
        if (tile.isGate()) {
            return gatesOpen;
        }
        return true;
    }

    private double blockClearCost(GameMap map, Position pos) {
        return blockClearCost(map.getTile(pos));
    }

    private double blockClearCost(Tile tile) {
        if (tile == null) {
            return 0.0;
        }
        if (tile.getType() == TileType.REINFORCED_BLOCK
                || (tile.getBlock() instanceof ReinforcedBlock && tile.getBlock().isActive())) {
            return CLEAR_COST_REINFORCED;
        }
        if (tile.getType() == TileType.DESTRUCTIBLE_BLOCK
                || (tile.getBlock() instanceof DestructibleBlock && tile.getBlock().isActive())) {
            return CLEAR_COST_DESTRUCTIBLE;
        }
        return 0.0;
    }

    private record StateNode(int x, int y, int g, double cost) {
    }

    private record PathResult(double totalTime, double moveTime, Set<Position> clearedBlocks) {
    }

    private final class SearchTable {
        private final GameMap map;
        private final Position start;
        private final double[][][] dist;
        private final double[][][] moveDist;
        private final int[][][] prevX;
        private final int[][][] prevY;
        private final int[][][] prevG;

        SearchTable(GameMap map, Position start, double[][][] dist, double[][][] moveDist,
                    int[][][] prevX, int[][][] prevY, int[][][] prevG) {
            this.map = map;
            this.start = start;
            this.dist = dist;
            this.moveDist = moveDist;
            this.prevX = prevX;
            this.prevY = prevY;
            this.prevG = prevG;
        }

        boolean isReachable(Position pos) {
            if (pos == null || !isWithinTable(pos)) {
                return false;
            }
            return Double.isFinite(dist[pos.getY()][pos.getX()][0])
                    || Double.isFinite(dist[pos.getY()][pos.getX()][1]);
        }

        PathResult getBestPath(Position target) {
            PathResult r0 = getPath(target, false);
            PathResult r1 = getPath(target, true);
            if (r0 == null) return r1;
            if (r1 == null) return r0;
            return r0.totalTime <= r1.totalTime ? r0 : r1;
        }

        PathResult getPath(Position target, boolean gatesOpen) {
            if (target == null || !isWithinTable(target)) {
                return null;
            }
            int g = gatesOpen ? 1 : 0;
            double total = dist[target.getY()][target.getX()][g];
            if (!Double.isFinite(total)) {
                return null;
            }
            double moves = moveDist[target.getY()][target.getX()][g];
            Set<Position> cleared = new HashSet<>();
            int cx = target.getX();
            int cy = target.getY();
            int cg = g;
            while (!(cx == start.getX() && cy == start.getY() && prevX[cy][cx][cg] == -1)) {
                Position curPos = new Position(cx, cy);
                if (blockClearCost(map, curPos) > 0) {
                    cleared.add(curPos);
                }
                int px = prevX[cy][cx][cg];
                int py = prevY[cy][cx][cg];
                int pg = prevG[cy][cx][cg];
                if (px < 0) {
                    break;
                }
                cx = px;
                cy = py;
                cg = pg;
            }
            return new PathResult(total, moves, cleared);
        }

        private boolean isWithinTable(Position p) {
            return p.getY() >= 0 && p.getY() < dist.length && p.getX() >= 0 && p.getX() < dist[0].length;
        }
    }
}
