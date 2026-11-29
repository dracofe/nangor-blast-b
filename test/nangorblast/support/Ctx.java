package nangorblast.support;

import nangorblast.core.GameContext;
import nangorblast.map.GameMap;

/** Pembuat GameContext asli (tanpa file map) untuk tes. */
public final class Ctx {
    private Ctx() {
    }

    public static GameContext make() {
        return new GameContext(new GameMap(), null);
    }
}
