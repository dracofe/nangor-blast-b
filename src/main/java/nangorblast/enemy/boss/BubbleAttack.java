package nangorblast.enemy.boss;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.common.CollisionChecker;

import java.util.ArrayList;
import java.util.List;

/** Shoots a bubble at the player's tile (2 bubbles in phase 2) */
public class BubbleAttack extends AttackPattern {

    private static final Direction[] SECOND_TARGET_ORDER = {
        Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.DOWN
    };

    public BubbleAttack() {
        super("Bubble Attack", false);
    }

    public int getBubbleCount(int phase) {
        if (phase >= 2) {
            return 2;
        }
        return 1;
    }

    @Override
    public double getDuration(int phase) {
        return 0.75;
    }

    @Override
    public boolean canUse(BossEnemy boss, CollisionChecker col, Position playerPos) {
        if (playerPos == null) {
            return false;
        }
        return !path(boss.getPosition(), playerPos, col).isEmpty();
    }

    @Override
    public BossAttack createAttack(BossEnemy boss, CollisionChecker col, Position playerPos) {
        int phase = boss.getCurrentPhase();
        List<Projectile> bubbles = new ArrayList<Projectile>();
        addBubble(bubbles, boss.getPosition(), playerPos, col);
        if (getBubbleCount(phase) >= 2) {
            Position second = secondTarget(boss, playerPos, col);
            if (second != null) {
                addBubble(bubbles, boss.getPosition(), second, col);
            }
        }
        return new ProjectileAttack(this, bubbles, getDuration(phase));
    }

    private void addBubble(List<Projectile> bubbles, Position from, Position target, CollisionChecker col) {
        List<Position> tiles = path(from, target, col);
        if (tiles.isEmpty()) {
            return;
        }
        Position start = tiles.remove(0);
        bubbles.add(new Projectile(start, tiles));
    }

    /** First tile next to the player (left, right, up, down) that an attack can reach */
    private Position secondTarget(BossEnemy boss, Position playerPos, CollisionChecker col) {
        for (Direction d : SECOND_TARGET_ORDER) {
            Position p = playerPos.move(d);
            if (col.isInBounds(p) && !col.blocksExplosion(p) && !p.equals(boss.getPosition())) {
                return p;
            }
        }
        return null;
    }
}
