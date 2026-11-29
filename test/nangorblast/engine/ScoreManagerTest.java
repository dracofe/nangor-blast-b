package nangorblast.engine;

import nangorblast.core.GameContext;
import nangorblast.support.Ctx;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScoreManagerTest {
    private ScoreManager score;
    private GameContext ctx;

    @BeforeEach
    void setUp() {
        score = new ScoreManager();
        ctx = Ctx.make();
        score.reset(ctx);
    }

    @Test
    void startsFromZero() {
        assertEquals(0, ctx.getScore());
    }

    @Test
    void addsPointsPerSpec() {
        score.addScore(ctx, ScoreManager.NORMAL_ENEMY_POINTS);
        score.addScore(ctx, ScoreManager.BOSS_POINTS);
        score.addScore(ctx, ScoreManager.CERBERUS_ALTAIR_POINTS);
        assertEquals(100 + 500 + 250, ctx.getScore());
    }

    @Test
    void rejectsNegativePoints() {
        assertThrows(IllegalArgumentException.class, () -> score.addScore(ctx, -1));
    }

    @Test
    void winBonusIsLivesTimes100PlusSecondsTimes10() {
        ctx.setRemainingTime(120);
        ctx.setScore(300);
        int bonus = score.applyWinBonus(ctx, 2);
        assertEquals(2 * 100 + 120 * 10, bonus);
        assertEquals(300 + 1400, ctx.getScore());
    }

    @Test
    void winBonusAppliedOnlyOnce() {
        ctx.setRemainingTime(10);
        score.applyWinBonus(ctx, 1);
        int before = ctx.getScore();
        assertEquals(0, score.applyWinBonus(ctx, 1));
        assertEquals(before, ctx.getScore());
    }

    @Test
    void negativeLivesCountAsZeroInBonus() {
        ctx.setRemainingTime(7);
        assertEquals(70, score.applyWinBonus(ctx, -2));
    }

    @Test
    void getScoreTracksLastKnownTotal() {
        score.addScore(ctx, 250);
        assertEquals(250, score.getScore());
        score.reset(ctx);
        assertEquals(0, score.getScore());
    }

    @Test
    void resetBringsScoreBackToZeroAndAllowsBonusAgain() {
        ctx.setRemainingTime(5);
        score.applyWinBonus(ctx, 1);
        score.reset(ctx);
        assertEquals(0, ctx.getScore());
        assertEquals(150, score.applyWinBonus(ctx, 1));
    }
}
