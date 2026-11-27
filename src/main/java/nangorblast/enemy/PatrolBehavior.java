package nangorblast.enemy;

import nangorblast.common.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Walks back and forth (ping-pong) along a straight list of waypoints
 * If the next waypoint is blocked the enemy turns around; if both sides are blocked it waits
 */
public class PatrolBehavior implements MovementBehavior {
    private List<Position> waypoints;
    private int index;
    private boolean forward;

    /** Creates a patrol over the given waypoints (neighbouring waypoints must be adjacent tiles) */
    public PatrolBehavior(List<Position> waypoints) {
        this.waypoints = new ArrayList<Position>();
        if (waypoints != null) {
            this.waypoints.addAll(waypoints);
        }
        this.index = 0;
        this.forward = true;
    }

    @Override
    public Position nextPosition(NormalEnemy self, CollisionChecker col, Position playerPos) {
        if (waypoints.size() < 2) {
            return null;
        }
        int here = waypoints.indexOf(self.getPosition());
        if (here == -1) {
            return null;
        }
        index = here;

        Position target = nextWaypoint(col);
        if (target == null) {
            forward = !forward;
            target = nextWaypoint(col);
        }
        return target;
    }

    /** The waypoint the enemy was last standing on */
    public Position currentWaypoint() {
        if (waypoints.isEmpty()) {
            return null;
        }
        return waypoints.get(index);
    }

    /** The waypoint closest to from (Manhattan distance, first one wins a tie) */
    public Position nearestWaypoint(Position from) {
        Position best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Position w : waypoints) {
            int d = w.manhattanDistance(from);
            if (d < bestDistance) {
                best = w;
                bestDistance = d;
            }
        }
        return best;
    }

    /** A copy of the route */
    public List<Position> getWaypoints() {
        return new ArrayList<Position>(waypoints);
    }

    public boolean isForward() {
        return forward;
    }

    private Position nextWaypoint(CollisionChecker col) {
        int next;
        if (forward) {
            next = index + 1;
        } else {
            next = index - 1;
        }
        if (next < 0 || next >= waypoints.size()) {
            return null;
        }
        Position p = waypoints.get(next);
        if (!col.isWalkableForEnemy(p)) {
            return null;
        }
        return p;
    }
}
