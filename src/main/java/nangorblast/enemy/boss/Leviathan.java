package nangorblast.enemy.boss;

import nangorblast.common.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Blue Resort boss: 8 health, 500 points, four water attacks */
public class Leviathan extends BossEnemy {
    public static final int MAX_HEALTH = 8;
    public static final int SCORE = 500;

    private List<AttackPattern> patterns;

    public Leviathan(Position spawn) {
        this(spawn, new Random());
    }

    public Leviathan(Position spawn, Random random) {
        super(spawn, MAX_HEALTH, SCORE, random);
        patterns = new ArrayList<AttackPattern>();
        patterns.add(new TailSplash());
        patterns.add(new AnglerSmash());
        patterns.add(new BubbleAttack());
        patterns.add(new Tsunami());
    }

    @Override
    protected List<AttackPattern> getPatterns() {
        return new ArrayList<AttackPattern>(patterns);
    }

    @Override
    public char getSymbol() {
        return 'B';
    }
}
