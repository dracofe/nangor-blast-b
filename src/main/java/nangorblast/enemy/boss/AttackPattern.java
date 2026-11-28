package nangorblast.enemy.boss;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.common.CollisionChecker;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A kind of boss attack. Builds a BossAttack and has helpers for attack shapes */
public abstract class AttackPattern {
    protected String name;
    protected boolean makesVulnerable;

    public AttackPattern(String name, boolean makesVulnerable) {
        this.name = name;
        this.makesVulnerable = makesVulnerable;
    }

    public String getName() {
        return name;
    }

    /** True if the boss can be damaged during the cooldown after this attack */
    public boolean makesBossVulnerable() {
        return makesVulnerable;
    }

    public boolean canUse(BossEnemy boss, CollisionChecker col, Position playerPos) {
        return true;
    }

    public abstract double getDuration(int phase);

    /** Called when the warning starts, so the target is fixed from here */
    public abstract BossAttack createAttack(BossEnemy boss, CollisionChecker col, Position playerPos);

    /** Square of tiles around c, without c, skipping blocks */
    protected Set<Position> around(Position c, int radius, CollisionChecker col) {
        Set<Position> result = new HashSet<Position>();
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                Position p = c.move(dx, dy);
                if (!p.equals(c) && col.isInBounds(p) && !col.blocksExplosion(p)) {
                    result.add(p);
                }
            }
        }
        return result;
    }

    /** Up to len tiles from "from" (not included) in direction d, stops before a block */
    protected Set<Position> line(Position from, Direction d, int len, CollisionChecker col) {
        Set<Position> result = new HashSet<Position>();
        Position p = from;
        for (int i = 0; i < len; i++) {
            p = p.move(d);
            if (col.blocksExplosion(p)) {
                break;
            }
            result.add(p);
        }
        return result;
    }

    /** Every tile in row y, skipping blocks */
    protected Set<Position> row(int y, CollisionChecker col) {
        Set<Position> result = new HashSet<Position>();
        int x = 0;
        while (col.isInBounds(new Position(x, y))) {
            Position p = new Position(x, y);
            if (!col.blocksExplosion(p)) {
                result.add(p);
            }
            x++;
        }
        return result;
    }

    /** Every tile in column x, skipping blocks */
    protected Set<Position> column(int x, CollisionChecker col) {
        Set<Position> result = new HashSet<Position>();
        int y = 0;
        while (col.isInBounds(new Position(x, y))) {
            Position p = new Position(x, y);
            if (!col.blocksExplosion(p)) {
                result.add(p);
            }
            y++;
        }
        return result;
    }

    /** L-shaped path (horizontal first, then vertical) from "from" (not included) to "to", stops before a block */
    protected List<Position> path(Position from, Position to, CollisionChecker col) {
        List<Position> result = new ArrayList<Position>();
        Position p = from;
        while (!p.equals(to)) {
            if (p.getX() < to.getX()) {
                p = p.move(Direction.RIGHT);
            } else if (p.getX() > to.getX()) {
                p = p.move(Direction.LEFT);
            } else if (p.getY() < to.getY()) {
                p = p.move(Direction.DOWN);
            } else {
                p = p.move(Direction.UP);
            }
            if (col.blocksExplosion(p)) {
                break;
            }
            result.add(p);
        }
        return result;
    }
}
