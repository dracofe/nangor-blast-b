package nangorblast.core;

import nangorblast.engine.ScoreManager;
import nangorblast.map.GameMap;
import org.junit.jupiter.api.Test;

import java.util.concurrent.locks.ReentrantLock;

import static org.junit.jupiter.api.Assertions.*;

class GameContextTest {

    @Test
    void startsWithZeroScoreAndFullTime() {
        GameConfig config = GameConfig.defaults();
        GameContext ctx = new GameContext(config, new GameMap(), null, new ScoreManager(), new ReentrantLock());
        assertEquals(0, ctx.getScore());
        assertEquals(config.getTimeLimitSec(), ctx.getRemainingTime());
    }

    @Test
    void scoreCannotBeNegative() {
        GameContext ctx = new GameContext(new GameMap(), null);
        ctx.setScore(250);
        assertEquals(250, ctx.getScore());
        assertThrows(IllegalArgumentException.class, () -> ctx.setScore(-1));
    }

    @Test
    void remainingTimeStopsAtZero() {
        GameContext ctx = new GameContext(new GameMap(), null);
        ctx.setRemainingTime(-5);
        assertEquals(0, ctx.getRemainingTime());
    }

    @Test
    void rejectsMissingDependencies() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameContext(null, new GameMap(), null, new ScoreManager(), new ReentrantLock()));
    }
}
