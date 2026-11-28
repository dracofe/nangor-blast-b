package nangorblast.enemy;

import nangorblast.bomb.Explosion;
import nangorblast.bomb.ExplosionListener;
import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.enemy.boss.BossEnemy;
import nangorblast.engine.ScoreManager;
import nangorblast.engine.Updatable;
import nangorblast.map.GameMap;
import nangorblast.player.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.logging.Logger;

/** Updates all enemies once per tick while holding the shared game lock */
public class EnemyManager implements Updatable, ExplosionListener {
    private static final Logger LOG = Logger.getLogger(EnemyManager.class.getName());

    private GameContext ctx;
    private Lock lock;
    private ScoreManager scoreManager;
    private BossEnemy boss;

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
            if (enemy instanceof BossEnemy) {
                boss = (BossEnemy) enemy;
            }
        } finally {
            lock.unlock();
        }
    }

    public void addEnemies(List<Enemy> enemies) {
        for (Enemy e : enemies) {
            addEnemy(e);
        }
    }

    /** Order: move or attack, explosions, player hits, remove dead */
    // TEMP: GameContext getMap/getPlayer/getEnemies/getExplosions (Person 5)
    protected void tick(double dt) {
        lock.lock();
        try {
            GameMap map = ctx.getMap();
            Position playerPos = null;
            if (ctx.getPlayer() != null) {
                playerPos = ctx.getPlayer().getPosition();
            }
            EnemyCollisionChecker col = EnemyCollisionChecker.of(ctx);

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
            for (Explosion ex : ctx.getExplosions()) {
                applyExplosion(ex);
            }
            checkPlayerContact();
            removeDefeated();
        } finally {
            lock.unlock();
        }
    }

    // TEMP: ExplosionListener (Person 1)
    @Override
    public void onExplosion(Explosion e) {
        lock.lock();
        try {
            applyExplosion(e);
            removeDefeated();
        } finally {
            lock.unlock();
        }
    }

    /** Each enemy is damaged at most once per explosion */
    // TEMP: Explosion getAffectedTiles/getBombType/isActive (Person 1)
    private void applyExplosion(Explosion e) {
        if (e == null || !e.isActive()) {
            return;
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy.isActive() && e.getAffectedTiles().contains(enemy.getPosition())) {
                int damage = enemy.explosionDamage(e.getBombType());
                if (damage > 0 && enemy.markHitBy(e)) {
                    enemy.takeDamage(damage);
                }
            }
        }
    }

    /** Removes dead enemies, clears their tile and gives their score once */
    // TEMP: ScoreManager.addScore (Person 4)
    private void removeDefeated() {
        List<Enemy> dead = new ArrayList<Enemy>();
        for (Enemy e : ctx.getEnemies()) {
            if (!e.isAlive()) {
                dead.add(e);
            }
        }
        for (Enemy e : dead) {
            ctx.getEnemies().remove(e);
            ctx.getMap().setEnemyOccupied(e.getPosition(), false);
            if (scoreManager != null) {
                scoreManager.addScore(ctx, e.getScoreValue());
            }
            LOG.info(e.getClass().getSimpleName() + " removed, +" + e.getScoreValue() + " points");
        }
    }

    /** Touching an enemy or being hit by a boss attack costs at most one life per tick */
    // TEMP: Player.takeDamage() (Person 1)
    private void checkPlayerContact() {
        boolean hit = false;
        if (boss != null && boss.pollPlayerHit()) {
            LOG.info("Boss attack hit the player");
            hit = true;
        }
        Player player = ctx.getPlayer();
        if (player == null) {
            return;
        }
        for (Enemy e : ctx.getEnemies()) {
            if (e.isActive() && e.getPosition().equals(player.getPosition())) {
                LOG.info(e.getClass().getSimpleName() + " touched the player at " + player.getPosition());
                hit = true;
            }
        }
        if (hit) {
            player.takeDamage();
        }
    }

    public BossEnemy getBoss() {
        return boss;
    }

    /** Tiles the view should draw as boss warning ('!') */
    public Set<Position> getWarningTiles() {
        lock.lock();
        try {
            if (boss == null || !boss.isActive()) {
                return new HashSet<Position>();
            }
            return boss.getWarningTiles();
        } finally {
            lock.unlock();
        }
    }

    /** Tiles the view should draw as an active boss attack ('~') */
    public Set<Position> getAttackTiles() {
        lock.lock();
        try {
            if (boss == null || !boss.isActive()) {
                return new HashSet<Position>();
            }
            return boss.getAttackTiles();
        } finally {
            lock.unlock();
        }
    }

    public boolean isBossDefeated() {
        return boss != null && !boss.isAlive();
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
