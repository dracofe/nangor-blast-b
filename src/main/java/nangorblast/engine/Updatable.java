package nangorblast.engine;

import nangorblast.core.GameContext;

/** STUB (owner: Person 4). Anything the game loop updates once per tick. */
public interface Updatable {
    void update(GameContext ctx, double dt);
}
