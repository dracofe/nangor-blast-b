package nangorblast.engine;

import nangorblast.core.GameContext;
import nangorblast.support.Ctx;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTimerTest {
    private GameTimer timer;
    private GameContext ctx;

    @BeforeEach
    void setUp() {
        timer = new GameTimer(300);
        ctx = Ctx.make();
        timer.reset(ctx);
    }

    @Test
    void startsAtLimit() {
        assertEquals(300, ctx.getRemainingTime());
        assertFalse(timer.isExpired(ctx));
    }

    @Test
    void decreasesWithDelta() {
        timer.update(ctx, 1.0);
        assertEquals(299, ctx.getRemainingTime());
        timer.update(ctx, 0.5);
        assertEquals(299, ctx.getRemainingTime()); // 298.5 dibulatkan ke atas
        timer.update(ctx, 0.5);
        assertEquals(298, ctx.getRemainingTime());
    }

    @Test
    void expiresAtZeroAndNeverGoesNegative() {
        timer.update(ctx, 299.5);
        assertEquals(1, ctx.getRemainingTime());
        assertFalse(timer.isExpired(ctx));
        timer.update(ctx, 5);
        assertEquals(0, ctx.getRemainingTime());
        assertTrue(timer.isExpired(ctx));
        timer.update(ctx, 5);
        assertEquals(0, ctx.getRemainingTime());
    }

    @Test
    void resetRestoresLimit() {
        timer.update(ctx, 400);
        assertTrue(timer.isExpired(ctx));
        timer.reset(ctx);
        assertEquals(300, ctx.getRemainingTime());
        assertFalse(timer.isExpired(ctx));
    }

    @Test
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new GameTimer(0));
        assertThrows(IllegalArgumentException.class, () -> timer.update(ctx, -1));
    }
}
