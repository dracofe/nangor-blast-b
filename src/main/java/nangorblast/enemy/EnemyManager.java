package nangorblast.enemy;

import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.engine.ScoreManager;
import nangorblast.engine.Updatable;
import nangorblast.map.GameMap;
import nangorblast.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.logging.Logger;

/** Updates all enemies once per tick while holding the shared game lock */
public class EnemyManager implements Updatable {
    private static final Logger LOG = Logger.getLogger(EnemyManager.class.getName());

    private GameContext ctx;
    private Lock lock;
    private ScoreManager scoreManager;

    // TEMP: GameContext (Person 5), ScoreManager (Person 4)
    public EnemyManager(GameContext ctx, Lock lock, ScoreManager sm) {
        this.ctx = ctx;
        this.lock = lock;
        this.scoreManager = sm;
    }

    // TEMP: Updatable (Person 4)
    @Override
    public void update(GameContext ctx, double dt) {
        tick(dt);
    }

    /** Adds an enemy to the game and marks its tile */
    public void addEnemy(Enemy enemy) {
        lock.lock();
        try {
            ctx.getEnemies().add(enemy);
            ctx.getMap().setEnemyOccupied(enemy.getPosition(), true);
        } finally {
            lock.unlock();
        }
    }

    public void addEnemies(List<Enemy> enemies) {
        for (Enemy e : enemies) {
            addEnemy(e);
        }
    }

    // TEMP: GameContext getMap/getPlayer/getEnemies (Person 5)
    protected void tick(double dt) {
        lock.lock();
        try {
            GameMap map = ctx.getMap();
            Position playerPos = null;
            if (ctx.getPlayer() != null) {
                playerPos = ctx.getPlayer().getPosition();
            }
            MapCollisionChecker col = MapCollisionChecker.of(ctx);

            for (Enemy e : ctx.getEnemies()) {
                if (e.isActive()) {
                    Position before = e.getPosition();
                    e.act(dt, col, playerPos);
                    Position after = e.getPosition();
                    if (!before.equals(after)) {
                        map.setEnemyOccupied(before, false);
                        map.setEnemyOccupied(after, true);
                    }
                }
            }
            checkPlayerContact();
        } finally {
            lock.unlock();
        }
    }

    // TEMP: Player.takeDamage() (Person 1)
    private void checkPlayerContact() {
        Player player = ctx.getPlayer();
        if (player == null) {
            return;
        }
        for (Enemy e : ctx.getEnemies()) {
            if (e.isActive() && e.getPosition().equals(player.getPosition())) {
                LOG.info(e.getClass().getSimpleName() + " touched the player at " + player.getPosition());
                player.takeDamage();
                return;
            }
        }
    }

    /** True when no enemy (boss included) is still active */
    public boolean allEnemiesDefeated() {
        lock.lock();
        try {
            for (Enemy e : ctx.getEnemies()) {
                if (e.isActive()) {
                    return false;
                }
            }
            return true;
        } finally {
            lock.unlock();
        }
    }

    public int getActiveEnemyCount() {
        lock.lock();
        try {
            int count = 0;
            for (Enemy e : ctx.getEnemies()) {
                if (e.isActive()) {
                    count++;
                }
            }
            return count;
        } finally {
            lock.unlock();
        }
    }

    /** All active enemies of the given class (or its subclasses) */
    public <T extends Enemy> List<T> getEnemiesOfType(Class<T> type) {
        lock.lock();
        try {
            List<T> result = new ArrayList<T>();
            for (Enemy e : ctx.getEnemies()) {
                if (e.isActive() && type.isInstance(e)) {
                    result.add(type.cast(e));
                }
            }
            return result;
        } finally {
            lock.unlock();
        }
    }
}
