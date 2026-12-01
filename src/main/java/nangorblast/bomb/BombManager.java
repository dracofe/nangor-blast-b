package nangorblast.bomb;

import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.engine.Updatable;
import nangorblast.map.GameMap;
import nangorblast.map.Tile;
import nangorblast.map.TileType;
import nangorblast.map.block.Block;
import nangorblast.map.block.DestructibleBlock;
import nangorblast.player.Player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

public class BombManager implements Updatable {
    private static final Logger LOG = Logger.getLogger(BombManager.class.getName());

    private final GameContext ctx;
    private final BlastCalculator calculator;
    private final BombFactory factory = new BombFactory();
    private final List<ExplosionListener> listeners = new ArrayList<>();

    public BombManager(GameContext ctx) {
        this.ctx = ctx;
        this.calculator = new BlastCalculator(ctx.getMap());
    }

    public void addListener(ExplosionListener listener) {
        listeners.add(listener);
    }

    public boolean placeBomb() {
        ctx.getLock().lock();
        try {
            Player player = ctx.getPlayer();
            Position position = player.getPosition();
            Tile tile = ctx.getMap().getTile(position);
            if (!tile.isWalkable() || tile.hasBomb() || !player.onBombPlaced()) {
                return false;
            }
            Bomb bomb = factory.create(player.getSelectedBomb(), player);
            ctx.getBombs().add(bomb);
            ctx.getMap().setBombOccupied(position, true);
            LOG.info("Bomb " + bomb.getType() + " dipasang di " + position);
            if (isInstant()) {
                explode(List.of(bomb));
            }
            return true;
        } finally {
            ctx.getLock().unlock();
        }
    }

    public boolean detonateRemote() {
        ctx.getLock().lock();
        try {
            List<Bomb> remotes = new ArrayList<>();
            for (Bomb bomb : ctx.getBombs()) {
                if (bomb.getType() == BombType.REMOTE && bomb.getOwner() == ctx.getPlayer()) {
                    remotes.add(bomb);
                }
            }
            explode(remotes);
            return !remotes.isEmpty();
        } finally {
            ctx.getLock().unlock();
        }
    }

    @Override
    public void update(GameContext context, double dt) {
        ctx.getLock().lock();
        try {
            updateExplosions(dt);
            Set<Bomb> triggered = new LinkedHashSet<>();
            for (Bomb bomb : ctx.getBombs()) {
                if (bomb.tick(dt) || isInsideExplosion(bomb.getPosition())) {
                    triggered.add(bomb);
                }
            }
            explode(triggered);
            for (Explosion explosion : ctx.getExplosions()) {
                damagePlayer(explosion);
            }
        } finally {
            ctx.getLock().unlock();
        }
    }

    private boolean isInstant() {
        return ctx.getConfig().isInstantBomb();
    }

    private void updateExplosions(double dt) {
        for (Explosion explosion : new ArrayList<>(ctx.getExplosions())) {
            explosion.tick(dt);
            if (!explosion.isActive()) {
                ctx.getExplosions().remove(explosion);
                explosion.getOwner().onBombExploded();
                ctx.getPlayer().endDamageSource(explosion);
            }
        }
    }

    private boolean isInsideExplosion(Position position) {
        for (Explosion explosion : ctx.getExplosions()) {
            if (explosion.getAffectedTiles().contains(position)) {
                return true;
            }
        }
        return false;
    }

    private void explode(Collection<Bomb> initial) {
        Deque<Bomb> queue = new ArrayDeque<>(initial);
        Set<Bomb> exploded = new LinkedHashSet<>(initial);
        Set<Block> destroyed = new LinkedHashSet<>();
        List<Explosion> created = new ArrayList<>();
        while (!queue.isEmpty()) {
            Bomb bomb = queue.poll();
            BlastCalculator.Blast blast = calculator.calculate(bomb);
            created.add(new Explosion(bomb, blast.tiles()));
            destroyed.addAll(blast.destroyedBlocks());
            for (Bomb other : ctx.getBombs()) {
                if (blast.tiles().contains(other.getPosition()) && exploded.add(other)) {
                    queue.add(other);
                }
            }
        }
        for (Bomb bomb : exploded) {
            bomb.setActive(false);
            ctx.getBombs().remove(bomb);
            ctx.getMap().setBombOccupied(bomb.getPosition(), false);
        }
        destroyed.forEach(this::destroyBlock);
        ctx.getExplosions().addAll(created);
        for (Explosion explosion : created) {
            damagePlayer(explosion);
            for (ExplosionListener listener : listeners) {
                listener.onExplosion(explosion);
            }
        }
    }

    private void destroyBlock(Block block) {
        GameMap map = ctx.getMap();
        Tile tile = map.getTile(block.getPosition());
        if (block instanceof DestructibleBlock destructible) {
            tile.setPowerUp(destructible.destroyAndDropPowerUp());
        }
        map.removeBlock(block);
        tile.setType(TileType.WALKABLE);
    }

    private void damagePlayer(Explosion explosion) {
        Player player = ctx.getPlayer();
        if (isInstant() && explosion.getOwner() == player) {
            return;
        }
        if (explosion.getAffectedTiles().contains(player.getPosition())) {
            player.takeDamage(explosion, "Explosion");
        }
    }
}
