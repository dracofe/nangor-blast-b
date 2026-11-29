package nangorblast.engine;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.input.InputAction;
import nangorblast.map.GameMap;
import nangorblast.player.Player;

import java.util.List;

/**
 * TEMP (sampai Person 1 selesai): gerakan Player paling sederhana agar alur game bisa dicoba.
 * Hanya menggerakkan Player satu tile jika tile tujuan walkable. Pasang bomb, pilih bomb, dan detonasi
 * BELUM ada karena Bomb/Player asli milik Person 1 masih stub.
 *
 * Cara mengganti: Person 1 membuat PlayerActionHandler sendiri lalu memasangnya dengan
 * {@code ContextSession.setPlayerActions(handler)} (lihat Main). Kelas ini lalu bisa dihapus.
 */
public class BasicPlayerActions implements PlayerActionHandler {
    @Override
    public void handle(GameContext ctx, List<InputAction> actions) {
        Player player = ctx.getPlayer();
        if (player == null || !player.isActive()) {
            return;
        }
        for (InputAction action : actions) {
            Direction dir = toDirection(action);
            if (dir != null) {
                move(ctx.getMap(), player, dir);
            }
        }
    }

    private static void move(GameMap map, Player player, Direction dir) {
        Position from = player.getPosition();
        Position to = from.move(dir);
        if (!map.isValidCoordinate(to) || !map.isWalkable(to)) {
            return;
        }
        player.setPosition(to);
        map.onPlayerMove(from, to);
    }

    private static Direction toDirection(InputAction action) {
        switch (action) {
            case MOVE_UP:
                return Direction.UP;
            case MOVE_DOWN:
                return Direction.DOWN;
            case MOVE_LEFT:
                return Direction.LEFT;
            case MOVE_RIGHT:
                return Direction.RIGHT;
            default:
                return null;
        }
    }
}
