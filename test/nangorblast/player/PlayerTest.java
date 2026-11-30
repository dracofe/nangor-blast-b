package nangorblast.player;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    private final Set<Position> walls = new HashSet<>();
    private final Position spawn = new Position(1, 1);
    private double modifier = 1.0;
    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player(spawn, 3);
        player.setWorld(new GameWorld() {
            @Override
            public boolean isInBounds(Position p) {
                return p.isWithinBounds(5, 5);
            }

            @Override
            public boolean isWalkable(Position p) {
                return !walls.contains(p);
            }

            @Override
            public double speedModifier(Position p) {
                return modifier;
            }
        });
    }

    @Test
    void moveObeysSpeed() {
        assertEquals(MoveResult.MOVED, player.move(Direction.RIGHT));
        assertEquals(MoveResult.TOO_FAST, player.move(Direction.RIGHT));
        player.update(0.25);
        assertEquals(MoveResult.MOVED, player.move(Direction.RIGHT));
        assertEquals(new Position(3, 1), player.getPosition());
    }

    @Test
    void waterHalvesSpeed() {
        modifier = 0.5;
        player.move(Direction.RIGHT);
        player.update(0.25);
        assertEquals(MoveResult.TOO_FAST, player.move(Direction.RIGHT));
        player.update(0.25);
        assertEquals(MoveResult.MOVED, player.move(Direction.RIGHT));
    }

    @Test
    void wallBlocksMove() {
        walls.add(new Position(2, 1));
        assertEquals(MoveResult.BLOCKED, player.move(Direction.RIGHT));
        assertEquals(spawn, player.getPosition());
    }

    @Test
    void mapEdgeBlocksMove() {
        player.setPosition(new Position(0, 0));
        assertEquals(MoveResult.BLOCKED, player.move(Direction.LEFT));
    }

    @Test
    void damageRespawnsWithInvulnerability() {
        player.setPosition(new Position(4, 4));
        assertTrue(player.takeDamage());
        assertEquals(spawn, player.getPosition());
        assertFalse(player.takeDamage());
        player.update(1.4);
        assertTrue(player.isInvulnerable());
        player.update(0.1);
        assertTrue(player.takeDamage());
        assertEquals(1, player.getLives());
    }

    @Test
    void respawnAvoidsOccupiedSpawn() {
        walls.add(spawn);
        player.takeDamage();
        assertEquals(1, spawn.manhattanDistance(player.getPosition()));
    }

    @Test
    void sameActivationDamagesOnce() {
        Object blast = new Object();
        assertTrue(player.takeDamage(blast, "Explosion"));
        player.update(1.5);
        assertFalse(player.takeDamage(blast, "Explosion"));
        player.endDamageSource(blast);
        assertTrue(player.takeDamage(blast, "Explosion"));
    }

    @Test
    void lastLifeEndsPlayer() {
        Player last = new Player(spawn, 1);
        int[] lost = {0};
        last.setOnLose(() -> lost[0]++);
        last.takeDamage();
        last.takeDamage();
        assertEquals(1, lost[0]);
        assertFalse(last.isActive());
        assertEquals(MoveResult.DEAD, last.move(Direction.UP));
    }

    @Test
    void upgradesStopAtMaximum() {
        for (int i = 0; i < 10; i++) {
            player.increaseLives();
            player.increaseBombCapacity();
            player.increaseBlastRange();
        }
        assertEquals(Player.MAX_LIVES, player.getLives());
        assertEquals(Player.MAX_BOMB_CAPACITY, player.getBombCapacity());
        assertEquals(Player.MAX_BLAST_RANGE, player.getBlastRange());
    }

    @Test
    void bombCountFollowsCapacity() {
        assertTrue(player.onBombPlaced());
        assertFalse(player.onBombPlaced());
        player.onBombExploded();
        assertTrue(player.canPlaceBomb());
    }
}
