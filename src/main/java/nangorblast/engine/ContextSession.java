package nangorblast.engine;

import nangorblast.core.GameContext;
import nangorblast.enemy.EnemyManager;
import nangorblast.view.WorldView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementasi {@link GameSession} di atas {@link GameContext}: merangkai modul teman-teman tanpa mengubahnya.
 * <ul>
 *   <li>Enemy Loop: {@code ctx.getEnemyManager()} (Person 3), yang mengunci sendiri dengan lock sesi.</li>
 *   <li>Map Loop: pembaruan EnvironmentManager (Person 2) + updatable tambahan (bomb/explosion Person 1).</li>
 *   <li>Player Action: {@link BasicPlayerActions} sementara, ganti lewat {@link #setPlayerActions}.</li>
 * </ul>
 */
public class ContextSession implements GameSession {
    private final GameContext ctx;
    private final WorldView world;
    private final List<Updatable> mapUpdatables = new CopyOnWriteArrayList<>();
    private volatile PlayerActionHandler playerActions = new BasicPlayerActions();

    public ContextSession(GameContext ctx) {
        this.ctx = ctx;
        this.world = new ContextWorldView(ctx);
        mapUpdatables.add((c, dt) -> c.getMap().getEnvironmentManager().update());
    }

    /** Person 1: pasang handler aksi Player yang asli. */
    public void setPlayerActions(PlayerActionHandler handler) {
        this.playerActions = handler;
    }

    /** Person 1/2: tambah sesuatu yang harus diperbarui tiap tick (mis. fuse bomb, umur explosion). Dipanggil dengan lock sesi. */
    public void addMapUpdatable(Updatable updatable) {
        mapUpdatables.add(updatable);
    }

    @Override
    public GameContext context() {
        return ctx;
    }

    @Override
    public WorldView world() {
        return world;
    }

    @Override
    public List<Updatable> enemyLoop() {
        EnemyManager manager = ctx.getEnemyManager();
        return manager == null ? List.of() : List.of(manager);
    }

    @Override
    public List<Updatable> mapLoop() {
        return new ArrayList<>(mapUpdatables);
    }

    @Override
    public PlayerActionHandler playerActions() {
        return playerActions;
    }

    @Override
    public boolean allEnemiesDefeated() {
        EnemyManager manager = ctx.getEnemyManager();
        return manager != null && manager.allEnemiesDefeated();
    }
}
