package nangorblast.engine;

import nangorblast.core.GameContext;
import nangorblast.input.InputAction;

import java.util.List;

/**
 * Titik sambung ke Person 1/2: memproses aksi pemain pada satu tick (F09.3 "Player Action").
 * Dipanggil engine saat stateLock sudah dipegang.
 */
@FunctionalInterface
public interface PlayerActionHandler {
    void handle(GameContext ctx, List<InputAction> actions);
}
