package nangorblast.enemy;

import nangorblast.bomb.Bomb;
import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.map.GameMap;
import nangorblast.map.Tile;

import java.util.ArrayList;
import java.util.List;

/** CollisionChecker that uses the real GameMap */
public class MapCollisionChecker implements CollisionChecker {
    private GameMap map;
    private List<Enemy> enemies;
    private List<Bomb> bombs;

    public MapCollisionChecker(GameMap map, List<Enemy> enemies, List<Bomb> bombs) {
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
    public static MapCollisionChecker of(GameContext ctx) {
        return new MapCollisionChecker(ctx.getMap(), ctx.getEnemies(), ctx.getBombs());
    }

    @Override
    public boolean isInside(Position pos) {
        return map.isValidCoordinate(pos);
    }

    @Override
    public boolean isWalkableForEnemy(Position pos) {
        if (!isInside(pos)) {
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

    /** a gate counts as a Block for boss attacks */
    @Override
    public boolean blocksAttack(Position pos) {
        if (!isInside(pos)) {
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
