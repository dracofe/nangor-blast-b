package nangorblast.enemy.boss;

import nangorblast.common.Position;
import nangorblast.common.CollisionChecker;

import java.util.Set;

/**
 * Hits "seluruh tile pada satu baris atau kolom" through the player (random choice), skipping blocks.
 * Phase 2 also hits the next row/column (+1, or -1 if +1 has no free tiles). Makes the boss vulnerable
 */
public class Tsunami extends AttackPattern {

    public Tsunami() {
        super("Tsunami", true);
    }

    public int getLineCount(int phase) {
        if (phase >= 2) {
            return 2;
        }
        return 1;
    }

    @Override
    public double getDuration(int phase) {
        return 1.5;
    }

    @Override
    public boolean canUse(BossEnemy boss, CollisionChecker col, Position playerPos) {
        return playerPos != null;
    }

    @Override
    public BossAttack createAttack(BossEnemy boss, CollisionChecker col, Position playerPos) {
        boolean horizontal = boss.getRandom().nextBoolean();
        return new AreaAttack(this, tiles(boss, col, playerPos, horizontal), getDuration(boss.getCurrentPhase()));
    }

    /** Tiles hit for a row (horizontal) or column through the player, without the boss tile */
    public Set<Position> tiles(BossEnemy boss, CollisionChecker col, Position playerPos, boolean horizontal) {
        Set<Position> result = fullLine(playerPos, 0, horizontal, col);
        if (getLineCount(boss.getCurrentPhase()) >= 2) {
            Set<Position> next = fullLine(playerPos, 1, horizontal, col);
            if (next.isEmpty()) {
                next = fullLine(playerPos, -1, horizontal, col);
            }
            result.addAll(next);
        }
        result.remove(boss.getPosition());
        return result;
    }

    private Set<Position> fullLine(Position playerPos, int offset, boolean horizontal, CollisionChecker col) {
        if (horizontal) {
            return row(playerPos.getY() + offset, col);
        }
        return column(playerPos.getX() + offset, col);
    }
}
