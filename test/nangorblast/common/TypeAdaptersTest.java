package nangorblast.common;

import nangorblast.bomb.BombType;
import nangorblast.powerup.PowerUpType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TypeAdaptersTest {

    @Test
    void parsesBombTypeCaseInsensitive() {
        assertEquals(BombType.PUMPED, TypeAdapters.parseBombType(" pumped "));
        assertEquals(BombType.NORMAL, TypeAdapters.parseBombType(null));
        assertThrows(IllegalArgumentException.class, () -> TypeAdapters.parseBombType("nuke"));
    }

    @Test
    void noneDirectionMeansStay() {
        Position p = new Position(3, 4);
        assertNull(TypeAdapters.parseDirection("None"));
        assertSame(p, TypeAdapters.moveOrStay(p, TypeAdapters.parseDirection("None")));
        assertEquals(new Position(3, 3), TypeAdapters.moveOrStay(p, TypeAdapters.parseDirection("Up")));
    }

    @Test
    void parsesPowerUpType() {
        assertEquals(PowerUpType.REMOTE_DETONATOR, TypeAdapters.parsePowerUpType("Remote_Detonator"));
        assertThrows(IllegalArgumentException.class, () -> TypeAdapters.parsePowerUpType("Bomb up"));
    }
}
