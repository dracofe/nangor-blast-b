package nangorblast.core;

import nangorblast.bomb.Bomb;
import nangorblast.bomb.Explosion;
import nangorblast.enemy.Enemy;
import nangorblast.map.GameMap;
import nangorblast.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * STUB (owner: Person 5). Shared game state passed to every Updatable each tick.
 * Only contains what the enemy module needs so it compiles. Replace with the real implementation.
 */
public class GameContext {
    private GameMap map;
    private Player player;
    private final List<Enemy> enemies = new ArrayList<Enemy>();
    private final List<Bomb> bombs = new ArrayList<Bomb>();
    private final List<Explosion> explosions = new ArrayList<Explosion>();

    public GameContext(GameMap map, Player player) {
        this.map = map;
        this.player = player;
    }

    public GameMap getMap() {
        return map;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public List<Bomb> getBombs() {
        return bombs;
    }

    public List<Explosion> getExplosions() {
        return explosions;
    }
}
