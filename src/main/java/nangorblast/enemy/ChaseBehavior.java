package nangorblast.enemy;

import nangorblast.common.CollisionChecker;

import nangorblast.common.Direction;
import nangorblast.common.Position;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.logging.Logger;

/** Chases the player within 3 tiles, otherwise goes back to patrolling */
public class ChaseBehavior implements MovementBehavior {
    private static final Logger LOG = Logger.getLogger(ChaseBehavior.class.getName());

    public static final int DETECTION_RANGE = 3;

    private static final Direction[] SEARCH_ORDER = {
        Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.DOWN
    };

    private PatrolBehavior patrol;
    private boolean chasing;

    public ChaseBehavior(PatrolBehavior patrol) {
        this.patrol = patrol;
        this.chasing = false;
    }

    @Override
    public Position nextPosition(NormalEnemy self, CollisionChecker col, Position playerPos) {
        Position here = self.getPosition();

        if (isPlayerDetected(here, playerPos)) {
            if (!chasing) {
                LOG.fine("Enemy at " + here + " starts chasing the player at " + playerPos);
            }
            chasing = true;
            List<Position> goal = new ArrayList<Position>();
            goal.add(playerPos);
            return nextStepToward(here, goal, col);
        }

        if (chasing) {
            LOG.fine("Enemy at " + here + " lost the player, going back to patrol");
        }
        chasing = false;
        if (patrol == null) {
            return null;
        }
        List<Position> route = patrol.getWaypoints();
        if (route.contains(here)) {
            return patrol.nextPosition(self, col, playerPos);
        }
        return nextStepToward(here, route, col);
    }

    public boolean isChasing() {
        return chasing;
    }

    public PatrolBehavior getPatrol() {
        return patrol;
    }

    private boolean isPlayerDetected(Position here, Position playerPos) {
        if (playerPos == null) {
            return false;
        }
        return here.manhattanDistance(playerPos) <= DETECTION_RANGE;
    }

    /** BFS: first step toward the closest goal, or null if none is reachable */
    private Position nextStepToward(Position from, List<Position> goals, CollisionChecker col) {
        if (goals.contains(from)) {
            return null;
        }
        Queue<Position> queue = new LinkedList<Position>();
        Map<Position, Position> cameFrom = new HashMap<Position, Position>();
        queue.add(from);
        cameFrom.put(from, null);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            for (Direction dir : SEARCH_ORDER) {
                Position next = current.move(dir);
                if (!cameFrom.containsKey(next) && col.isWalkable(next)) {
                    cameFrom.put(next, current);
                    if (goals.contains(next)) {
                        return firstStep(from, next, cameFrom);
                    }
                    queue.add(next);
                }
            }
        }
        return null;
    }

    private Position firstStep(Position from, Position goal, Map<Position, Position> cameFrom) {
        Position step = goal;
        while (!cameFrom.get(step).equals(from)) {
            step = cameFrom.get(step);
        }
        return step;
    }
}
