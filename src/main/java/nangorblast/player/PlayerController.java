package nangorblast.player;

import nangorblast.common.Direction;
import nangorblast.core.GameContext;
import nangorblast.engine.ContextSession;
import nangorblast.engine.PlayerActionHandler;
import nangorblast.input.InputAction;

import java.util.List;

public class PlayerController implements PlayerActionHandler {
    public static void install(ContextSession session) {
        session.setPlayerActions(new PlayerController());
        session.addMapUpdatable((ctx, dt) -> ctx.getPlayer().update(dt));
    }

    @Override
    public void handle(GameContext ctx, List<InputAction> actions) {
        for (InputAction action : actions) {
            Direction direction = toDirection(action);
            if (direction != null) {
                ctx.getPlayer().move(direction);
            }
        }
    }

    private static Direction toDirection(InputAction action) {
        return switch (action) {
            case MOVE_UP -> Direction.UP;
            case MOVE_DOWN -> Direction.DOWN;
            case MOVE_LEFT -> Direction.LEFT;
            case MOVE_RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }
}
