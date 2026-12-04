package nangorblast.map;

import nangorblast.common.Position;
import nangorblast.map.block.Block;
import nangorblast.map.block.DestructibleBlock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the 14x10 grid map for Nangor Blast (F07).
 * Encapsulates tiles, blocks, spawns, exit, and environmental mechanisms.
 */
public class GameMap {
    public static final int DEFAULT_WIDTH = 14;
    public static final int DEFAULT_HEIGHT = 10;

    private final int width;
    private final int height;
    private final Tile[][] tiles;
    private final List<Block> blocks;
    private final List<Position> normalEnemySpawns;
    private final EnvironmentManager environmentManager;

    private Position playerSpawn;
    private Position bossSpawn;
    private Position exitPosition;

    public GameMap() {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.tiles = new Tile[height][width];
        this.blocks = new ArrayList<>();
        this.normalEnemySpawns = new ArrayList<>();
        this.environmentManager = new EnvironmentManager();

        // Initialize default empty walkable tiles
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = new Tile(new Position(x, y), TileType.WALKABLE);
            }
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isValidCoordinate(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public boolean isValidCoordinate(Position pos) {
        return pos != null && isValidCoordinate(pos.getX(), pos.getY());
    }

    public Tile getTile(int x, int y) {
        if (!isValidCoordinate(x, y)) {
            return null;
        }
        return tiles[y][x];
    }

    public Tile getTile(Position pos) {
        if (pos == null) {
            return null;
        }
        return getTile(pos.getX(), pos.getY());
    }

    public void setTile(int x, int y, Tile tile) {
        if (isValidCoordinate(x, y) && tile != null) {
            Tile previous = tiles[y][x];
            if (previous != null) {
                if (previous.getBlock() != null) {
                    blocks.remove(previous.getBlock());
                }
                if (previous.getType() == TileType.SWITCH) {
                    environmentManager.unregisterSwitch(previous.getPosition());
                } else if (previous.isGate()) {
                    environmentManager.unregisterGate(previous.getPosition());
                }
                if (previous.getType() == TileType.EXIT && tile.getType() != TileType.EXIT
                        && previous.getPosition().equals(exitPosition)) {
                    exitPosition = null;
                }
            }
            tiles[y][x] = tile;
            if (tile.isGate()) {
                environmentManager.registerGate(tile);
            } else if (tile.getType() == TileType.SWITCH) {
                environmentManager.registerSwitch(tile.getPosition());
            }
            if (tile.hasBlock() && !blocks.contains(tile.getBlock())) {
                blocks.add(tile.getBlock());
            }
        }
    }

    public void setTile(Position pos, Tile tile) {
        if (pos != null) {
            setTile(pos.getX(), pos.getY(), tile);
        }
    }

    public Block getBlock(Position pos) {
        Tile tile = getTile(pos);
        return tile != null ? tile.getBlock() : null;
    }

    public void addBlock(Block block) {
        if (block == null) return;
        Tile tile = getTile(block.getPosition());
        if (tile != null) {
            Block existing = tile.getBlock();
            if (existing != null && existing != block) {
                blocks.remove(existing);
            }
            tile.setBlock(block);
            if (!blocks.contains(block)) {
                blocks.add(block);
            }
        }
    }

    public void removeBlock(Block block) {
        if (block == null) return;
        block.setActive(false);
        Tile tile = getTile(block.getPosition());
        if (tile != null && tile.getBlock() == block) {
            tile.setBlock(null);
        }
        blocks.remove(block);
    }

    public boolean isWalkable(Position pos) {
        Tile tile = getTile(pos);
        return tile != null && tile.isWalkable();
    }

    public boolean isExplosionBlocked(Position pos) {
        Tile tile = getTile(pos);
        return tile == null || tile.blocksExplosion();
    }

    public Position getPlayerSpawn() {
        return playerSpawn;
    }

    public void setPlayerSpawn(Position playerSpawn) {
        this.playerSpawn = playerSpawn;
    }

    public List<Position> getNormalEnemySpawns() {
        return Collections.unmodifiableList(normalEnemySpawns);
    }

    public void addNormalEnemySpawn(Position pos) {
        if (pos != null && !normalEnemySpawns.contains(pos)) {
            normalEnemySpawns.add(pos);
        }
    }

    public boolean removeNormalEnemySpawn(Position pos) {
        return pos != null && normalEnemySpawns.remove(pos);
    }

    public void setNormalEnemySpawns(List<Position> spawns) {
        this.normalEnemySpawns.clear();
        if (spawns != null) {
            this.normalEnemySpawns.addAll(spawns);
        }
    }

    public Position getBossSpawn() {
        return bossSpawn;
    }

    public void setBossSpawn(Position bossSpawn) {
        this.bossSpawn = bossSpawn;
    }

    public Position getExitPosition() {
        return exitPosition;
    }

    public void setExitPosition(Position exitPosition) {
        this.exitPosition = exitPosition;
        Tile tile = getTile(exitPosition);
        if (tile != null) {
            tile.setType(TileType.EXIT);
        }
    }

    public List<Block> getBlocks() {
        return Collections.unmodifiableList(blocks);
    }

    public EnvironmentManager getEnvironmentManager() {
        return environmentManager;
    }

    /**
     * Updates player position on the map, updating occupancy and environmental triggers.
     */
    public void onPlayerMove(Position oldPos, Position newPos) {
        if (oldPos != null) {
            Tile oldTile = getTile(oldPos);
            if (oldTile != null) {
                oldTile.setHasPlayer(false);
            }
        }
        if (newPos != null) {
            Tile newTile = getTile(newPos);
            if (newTile != null) {
                newTile.setHasPlayer(true);
                environmentManager.onPlayerStep(newPos);
            }
        }
        environmentManager.update();
    }

    /**
     * Updates enemy occupancy at a tile.
     */
    public void setEnemyOccupied(Position pos, boolean occupied) {
        Tile tile = getTile(pos);
        if (tile != null) {
            tile.setHasEnemy(occupied);
            environmentManager.update();
        }
    }

    /**
     * Updates bomb occupancy at a tile.
     */
    public void setBombOccupied(Position pos, boolean occupied) {
        Tile tile = getTile(pos);
        if (tile != null) {
            tile.setHasBomb(occupied);
            environmentManager.update();
        }
    }

    /**
     * Renders a textual representation of the map grid matching the specification legend.
     */
    public String renderToString() {
        StringBuilder sb = new StringBuilder();
        List<String> hiddenMetadata = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position p = new Position(x, y);
                if (p.equals(playerSpawn)) {
                    sb.append('P');
                } else if (normalEnemySpawns.contains(p)) {
                    sb.append('E');
                } else if (p.equals(bossSpawn)) {
                    sb.append('B');
                } else {
                    Tile tile = tiles[y][x];
                    sb.append(tile.getSymbol());
                    if (tile.hasBlock() && tile.getBlock() instanceof DestructibleBlock dBlock
                            && dBlock.getHiddenPowerUp() != null && !dBlock.isAutoAssignedPowerUp()) {
                        hiddenMetadata.add("; hidden-powerup " + x + "," + y + "=" + dBlock.getHiddenPowerUp().getSymbol());
                    }
                }
            }
            if (y < height - 1) {
                sb.append('\n');
            }
        }
        for (String line : hiddenMetadata) {
            sb.append('\n').append(line);
        }
        return sb.toString();
    }

    /**
     * Resets the map and environment to initial state (F00.4).
     */
    public void reset() {
        environmentManager.reset();
        for (Block b : blocks) {
            b.setActive(true);
            Tile t = getTile(b.getPosition());
            if (t != null) {
                t.setBlock(b);
            }
        }
    }
}
