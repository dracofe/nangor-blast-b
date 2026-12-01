package nangorblast.player;

import nangorblast.bomb.BombManager;
import nangorblast.bomb.BombType;
import nangorblast.common.Direction;
import nangorblast.core.GameContext;
import nangorblast.engine.ContextSession;
import nangorblast.engine.PlayerActionHandler;
import nangorblast.input.InputAction;
import nangorblast.powerup.PowerUpManager;

import java.util.List;

public class PlayerController implements PlayerActionHandler {
    private final BombManager bombs;
    private final PowerUpManager powerUps;

    public PlayerController(BombManager bombs, PowerUpManager powerUps) {
        this.bombs = bombs;
        this.powerUps = powerUps;
    }

    public static void install(ContextSession session) {
        GameContext context = session.context();
        BombManager bombs = new BombManager(context);
        PowerUpManager powerUps = new PowerUpManager();
        bombs.addListener(context.getEnemyManager());
        session.setPlayerActions(new PlayerController(bombs, powerUps));
        session.addMapUpdatable((ctx, dt) -> ctx.getPlayer().update(dt));
        session.addMapUpdatable(bombs);
        session.addMapUpdatable(powerUps);
    }

    @Override
    public void handle(GameContext ctx, List<InputAction> actions) {
        for (InputAction action : actions) {
            switch (action) {
                case MOVE_UP -> move(ctx, Direction.UP);
                case MOVE_DOWN -> move(ctx, Direction.DOWN);
                case MOVE_LEFT -> move(ctx, Direction.LEFT);
                case MOVE_RIGHT -> move(ctx, Direction.RIGHT);
                case PLACE_BOMB -> bombs.placeBomb();
                case SELECT_NORMAL -> select(ctx, BombType.NORMAL);
                case SELECT_PUMPED -> select(ctx, BombType.PUMPED);
                case SELECT_REMOTE -> select(ctx, BombType.REMOTE);
                case DETONATE -> bombs.detonateRemote();
                default -> { }
            }
        }
    }

    private void select(GameContext ctx, BombType type) {
        if (ctx.getPlayer().selectBomb(type) && ctx.getConfig().isInstantBomb()) {
            bombs.placeBomb();
        }
    }

    private void move(GameContext ctx, Direction direction) {
        if (ctx.getPlayer().move(direction) == MoveResult.MOVED) {
            powerUps.collect(ctx);
        }
    }
}
