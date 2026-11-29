package nangorblast.engine;

import nangorblast.core.GameContext;

/** Apa pun yang diperbarui game loop satu kali per tick (Enemy, EnemyManager, timer, bomb, environment). */
@FunctionalInterface
public interface Updatable {
    void update(GameContext ctx, double dt);
}
