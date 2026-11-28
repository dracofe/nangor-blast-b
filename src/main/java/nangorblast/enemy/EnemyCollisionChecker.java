package nangorblast.enemy;

import nangorblast.bomb.Bomb;
import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.map.GameMap;
import nangorblast.map.MapCollisionChecker;
import nangorblast.map.Tile;

import java.util.ArrayList;
import java.util.List;

/**
 * Enemy-specific collision rules on top of the shared map adapter.
 * Adds bomb and enemy occupancy checks for movement, and treats any gate as a wall for boss attacks.
 */
public class EnemyCollisionChecker extends MapCollisionChecker {
    private final GameMap map;
    private final List<Enemy> enemies;
    private final List<Bomb> bombs;

    public EnemyCollisionChecker(GameMap map, List<Enemy> enemies, List<Bomb> bombs) {
        super(map);
        this.map = map;
        if (enemies == null) {
            this.enemies = new ArrayList<Enemy>();
        } else {
            this.enemies = enemies;
        }
        if (bombs == null) {
            this.bombs = new ArrayList<Bomb>();
        } else {
            this.bombs = bombs;
        }
    }

    // TEMP: GameContext getMap/getEnemies/getBombs (Person 5)
    public static EnemyCollisionChecker of(GameContext ctx) {
        return new EnemyCollisionChecker(ctx.getMap(), ctx.getEnemies(), ctx.getBombs());
    }

    @Override
    public boolean isWalkable(Position pos) {
        if (!isInBounds(pos)) {
            return false;
        }
        Tile tile = map.getTile(pos);
        if (tile == null || !tile.isWalkable() || tile.hasBomb()) {
            return false;
        }
        if (hasBombAt(pos) || hasEnemyAt(pos)) {
            return false;
        }
        return true;
    }

    /** A gate counts as a Block for boss attacks */
    @Override
    public boolean blocksExplosion(Position pos) {
        if (!isInBounds(pos)) {
            return true;
        }
        Tile tile = map.getTile(pos);
        if (tile == null) {
            return true;
        }
        if (tile.isGate()) {
            return true;
        }
        return tile.blocksExplosion();
    }

    // TEMP: Bomb (Person 1)
    private boolean hasBombAt(Position pos) {
        for (Bomb bomb : bombs) {
            if (bomb.isActive() && pos.equals(bomb.getPosition())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasEnemyAt(Position pos) {
        for (Enemy enemy : enemies) {
            if (enemy.isActive() && pos.equals(enemy.getPosition())) {
                return true;
            }
        }
        return false;
    }
}
