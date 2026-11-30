package nangorblast.powerup;

import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.map.GameMap;
import nangorblast.player.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpManagerTest {
    private final Position at = new Position(3, 3);
    private final GameMap map = new GameMap();
    private final Player player = new Player(at, 3);
    private final GameContext ctx = new GameContext(map, player);
    private final PowerUpManager manager = new PowerUpManager();

    private void give(PowerUpType type) {
        map.getTile(at).setPowerUp(new PowerUp(at, type));
        assertTrue(manager.collect(ctx));
        assertFalse(map.getTile(at).hasPowerUp());
        assertFalse(manager.collect(ctx));
    }

    @Test
    void eachTypeHasItsEffect() {
        give(PowerUpType.BOMB_UP);
        give(PowerUpType.FIRE_UP);
        give(PowerUpType.HEART);
        give(PowerUpType.REMOTE_DETONATOR);
        give(PowerUpType.SPEED_UP);
        assertEquals(2, player.getBombCapacity());
        assertEquals(2, player.getBlastRange());
        assertEquals(4, player.getLives());
        assertTrue(player.isRemoteUnlocked());
        assertEquals(6.0, player.getSpeed());
    }

    @Test
    void speedStopsAtDouble() {
        for (int i = 0; i < 5; i++) {
            give(PowerUpType.SPEED_UP);
        }
        assertEquals(8.0, player.getSpeed());
    }

    @Test
    void effectsSurviveDamage() {
        give(PowerUpType.FIRE_UP);
        give(PowerUpType.REMOTE_DETONATOR);
        player.takeDamage();
        assertEquals(2, player.getBlastRange());
        assertTrue(player.isRemoteUnlocked());
    }

    @Test
    void itemElsewhereIsNotCollected() {
        map.getTile(1, 1).setPowerUp(new PowerUp(new Position(1, 1), PowerUpType.HEART));
        assertFalse(manager.collect(ctx));
        assertTrue(map.getTile(1, 1).hasPowerUp());
    }
}
