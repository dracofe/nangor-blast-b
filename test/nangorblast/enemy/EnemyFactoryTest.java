package nangorblast.enemy;

import nangorblast.TestMaps;
import nangorblast.core.GameConfig;
import nangorblast.enemy.boss.BossEnemy;
import nangorblast.map.GameMap;
import nangorblast.map.MapLoader;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Test integrasi spawn enemy (modul Person 3) yang dipakai F00. */
class EnemyFactoryTest {

    @Test
    void createsFiveNormalAndOneBossLast() {
        GameMap map = new MapLoader().loadFromString(TestMaps.VALID);
        List<Enemy> enemies = new EnemyFactory(new GameConfig(), 2, new Random(1)).createAll(map);

        assertEquals(6, enemies.size());
        assertInstanceOf(BossEnemy.class, enemies.get(5));
        for (int i = 0; i < 5; i++) {
            assertInstanceOf(NormalEnemy.class, enemies.get(i));
            assertEquals(map.getNormalEnemySpawns().get(i), enemies.get(i).getPosition());
        }
    }

    @Test
    void mapWithoutBossSpawnIsRejected() {
        GameMap map = new GameMap();
        assertThrows(EnemySpawnException.class, () -> new EnemyFactory(new GameConfig()).createAll(map));
    }

    @Test
    void chaseCountOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new EnemyFactory(new GameConfig(), 6));
    }
}
