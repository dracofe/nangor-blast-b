package nangorblast.enemy;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.core.GameConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/** Creates enemies and their patrol routes */
public class EnemyFactory {
    private static final Logger LOG = Logger.getLogger(EnemyFactory.class.getName());

    /** How many tiles a patrol may go on each side of the spawn */
    public static final int PATROL_REACH = 3;

    private GameConfig config;

    public EnemyFactory(GameConfig config) {
        this.config = config;
    }

    /**
     * Builds a straight patrol route through spawn
     * Counts free tiles (up to 3) on each side horizontally and vertically and keeps the longer axis
     * A tie goes to horizontal. If nothing is free the route is only the spawn (the enemy stands still)
     */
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
