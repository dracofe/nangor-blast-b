package nangorblast.enemy;

import nangorblast.common.CollisionChecker;

import nangorblast.common.Position;

import java.util.ArrayList;
import java.util.List;

/** Walks back and forth along the waypoints, turns around when blocked */
public class PatrolBehavior implements MovementBehavior {
    private List<Position> waypoints;
    private int index;
    private boolean forward;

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

    public Position currentWaypoint() {
        if (waypoints.isEmpty()) {
            return null;
        }
        return waypoints.get(index);
    }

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
        if (!col.isWalkable(p)) {
            return null;
        }
        return p;
    }
}
