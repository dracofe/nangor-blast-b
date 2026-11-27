package nangorblast.enemy;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.core.GameConfig;
import nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/** Creates enemies and their patrol routes */
public class EnemyFactory {
    private static final Logger LOG = Logger.getLogger(EnemyFactory.class.getName());

    public static final int PATROL_REACH = 3;
    public static final int NORMAL_ENEMY_COUNT = 5;
    public static final int DEFAULT_CHASE_COUNT = 2;

    private GameConfig config;
    private int chaseCount;

    public EnemyFactory(GameConfig config) {
        this(config, DEFAULT_CHASE_COUNT);
    }

    public EnemyFactory(GameConfig config, int chaseCount) {
        if (chaseCount < 0 || chaseCount > NORMAL_ENEMY_COUNT) {
            throw new IllegalArgumentException("chaseCount must be 0.." + NORMAL_ENEMY_COUNT);
        }
        this.config = config;
        this.chaseCount = chaseCount;
    }

    /** The last chaseCount spawns get Chase enemies, the rest get Patrol enemies */
    public List<Enemy> createAll(GameMap map) {
        checkSpawns(map);
        List<Position> spawns = map.getNormalEnemySpawns();
        int patrolCount = spawns.size() - chaseCount;

        List<Enemy> enemies = new ArrayList<Enemy>();
        for (int i = 0; i < spawns.size(); i++) {
            if (i < patrolCount) {
                enemies.add(createPatrolEnemy(spawns.get(i), map));
            } else {
                enemies.add(createChaseEnemy(spawns.get(i), map));
            }
        }
        LOG.info("Created " + patrolCount + " patrol and " + chaseCount + " chase enemies");
        return enemies;
    }

    public NormalEnemy createPatrolEnemy(Position spawn, GameMap map) {
        return createPatrolEnemy(spawn, new MapCollisionChecker(map, null, null));
    }

    public NormalEnemy createPatrolEnemy(Position spawn, CollisionChecker col) {
        PatrolBehavior patrol = new PatrolBehavior(buildPatrolRoute(spawn, col));
        return new NormalEnemy(spawn, NormalEnemy.DEFAULT_SPEED, patrol);
    }

    public NormalEnemy createChaseEnemy(Position spawn, GameMap map) {
        return createChaseEnemy(spawn, new MapCollisionChecker(map, null, null));
    }

    public NormalEnemy createChaseEnemy(Position spawn, CollisionChecker col) {
        PatrolBehavior patrol = new PatrolBehavior(buildPatrolRoute(spawn, col));
        return new NormalEnemy(spawn, NormalEnemy.DEFAULT_SPEED, new ChaseBehavior(patrol));
    }

    /** Straight route through spawn on the longer free axis (max 3 tiles each side) */
    public List<Position> buildPatrolRoute(Position spawn, CollisionChecker col) {
        int left = countFreeTiles(spawn, Direction.LEFT, col);
        int right = countFreeTiles(spawn, Direction.RIGHT, col);
        int up = countFreeTiles(spawn, Direction.UP, col);
        int down = countFreeTiles(spawn, Direction.DOWN, col);

        List<Position> route = new ArrayList<Position>();
        if (up + down > left + right) {
            for (int i = up; i >= 1; i--) {
                route.add(spawn.move(0, -i));
            }
            route.add(spawn);
            for (int i = 1; i <= down; i++) {
                route.add(spawn.move(0, i));
            }
        } else {
            for (int i = left; i >= 1; i--) {
                route.add(spawn.move(-i, 0));
            }
            route.add(spawn);
            for (int i = 1; i <= right; i++) {
                route.add(spawn.move(i, 0));
            }
        }
        LOG.fine("Patrol route for " + spawn + ": " + route);
        return route;
    }

    private void checkSpawns(GameMap map) {
        if (map == null) {
            throw new EnemySpawnException("Map is null");
        }
        int count = map.getNormalEnemySpawns().size();
        if (count != NORMAL_ENEMY_COUNT) {
            throw new EnemySpawnException("Expected " + NORMAL_ENEMY_COUNT + " enemy spawns but found " + count);
        }
        if (map.getBossSpawn() == null) {
            throw new EnemySpawnException("Map has no boss spawn");
        }
    }

    private int countFreeTiles(Position from, Direction dir, CollisionChecker col) {
        int count = 0;
        Position p = from;
        while (count < PATROL_REACH) {
            p = p.move(dir);
            if (!col.isWalkableForEnemy(p)) {
                break;
            }
            count++;
        }
        return count;
    }
}
