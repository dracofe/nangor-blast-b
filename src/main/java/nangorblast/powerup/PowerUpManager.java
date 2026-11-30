package nangorblast.powerup;

import nangorblast.core.GameContext;
import nangorblast.engine.Updatable;
import nangorblast.map.Tile;
import nangorblast.player.Player;

import java.util.logging.Logger;

public class PowerUpManager implements Updatable {
    private static final Logger LOG = Logger.getLogger(PowerUpManager.class.getName());

    @Override
    public void update(GameContext ctx, double dt) {
        collect(ctx);
    }

    public boolean collect(GameContext ctx) {
        ctx.getLock().lock();
        try {
            Player player = ctx.getPlayer();
            Tile tile = ctx.getMap().getTile(player.getPosition());
            if (!player.isAlive() || !tile.hasPowerUp()) {
                return false;
            }
            PowerUp powerUp = tile.getPowerUp();
            powerUp.setActive(false);
            tile.setPowerUp(null);
            apply(player, powerUp.getType());
            LOG.info("Power-up " + powerUp.getType().getDisplayName() + " diambil");
            return true;
        } finally {
            ctx.getLock().unlock();
        }
    }

    private static void apply(Player player, PowerUpType type) {
        switch (type) {
            case BOMB_UP -> player.increaseBombCapacity();
            case FIRE_UP -> player.increaseBlastRange();
            case SPEED_UP -> player.increaseSpeed();
            case REMOTE_DETONATOR -> player.unlockRemote();
            case HEART -> player.increaseLives();
        }
    }
}
