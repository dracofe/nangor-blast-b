package nangorblast.engine;

import nangorblast.bomb.Bomb;
import nangorblast.bomb.BombType;
import nangorblast.bomb.Explosion;
import nangorblast.common.Position;
import nangorblast.core.GameContext;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyManager;
import nangorblast.map.GameMap;
import nangorblast.player.Player;
import nangorblast.view.Renderable;
import nangorblast.view.WorldView;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter: membaca {@link GameContext} (milik Person 5) dan isinya (Player, GameMap, Enemy, Bomb, Explosion)
 * lalu menyajikannya sebagai {@link WorldView}. Dengan begini kelas teman-teman tidak perlu mengubah apa pun
 * atau mengimplementasikan interface tampilan: cukup menyediakan getter yang sudah ada.
 *
 * Simbol mengikuti legenda F07.2: P, E, B, * (Explosion), ! (Warning). Bomb memakai 'o' dan serangan boss aktif '~'.
 * Dipanggil engine saat memegang lock sesi.
 */
public class ContextWorldView implements WorldView {
    public static final char BOMB_SYMBOL = 'o';
    public static final char PUMPED_SYMBOL = 'O';
    public static final char REMOTE_SYMBOL = 'Q';
    public static final char EXPLOSION_SYMBOL = '*';
    public static final char WARNING_SYMBOL = '!';
    public static final char BOSS_ATTACK_SYMBOL = '~';
    public static final char PLAYER_SYMBOL = 'P';

    private static final int PRIORITY_WARNING = 5;
    private static final int PRIORITY_ATTACK = 25;

    private final GameContext ctx;

    public ContextWorldView(GameContext ctx) {
        this.ctx = ctx;
    }

    @Override
    public int playerLives() {
        Player player = ctx.getPlayer();
        return player == null ? 0 : player.getLives();
    }

    @Override
    public boolean playerAtExit() {
        Player player = ctx.getPlayer();
        Position exit = ctx.getMap().getExitPosition();
        return player != null && player.isActive() && exit != null && exit.equals(player.getPosition());
    }

    @Override
    public int mapWidth() {
        return ctx.getMap().getWidth();
    }

    @Override
    public int mapHeight() {
        return ctx.getMap().getHeight();
    }

    @Override
    public char baseTile(int x, int y) {
        return ctx.getMap().getTile(x, y).getSymbol();
    }

    @Override
    public List<Renderable> renderables() {
        List<Renderable> out = new ArrayList<>();
        GameMap map = ctx.getMap();

        EnemyManager manager = ctx.getEnemyManager();
        if (manager != null) {
            for (Position p : manager.getWarningTiles()) {
                out.add(new Glyph(p, WARNING_SYMBOL, PRIORITY_WARNING));
            }
            for (Position p : manager.getAttackTiles()) {
                out.add(new Glyph(p, BOSS_ATTACK_SYMBOL, PRIORITY_ATTACK));
            }
        }
        for (Bomb bomb : ctx.getBombs()) {
            if (bomb.isActive()) {
                out.add(new Glyph(bomb.getPosition(), bombSymbol(bomb.getType()), Renderable.PRIORITY_BOMB));
            }
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy.isActive()) {
                out.add(new Glyph(enemy.getPosition(), enemy.getSymbol(), Renderable.PRIORITY_ENEMY));
            }
        }
        Player player = ctx.getPlayer();
        if (player != null && player.isActive()) {
            out.add(new Glyph(player.getPosition(), PLAYER_SYMBOL, Renderable.PRIORITY_PLAYER));
        }
        for (Explosion explosion : ctx.getExplosions()) {
            if (explosion.isActive()) {
                for (Position p : explosion.getAffectedTiles()) {
                    if (map.isValidCoordinate(p)) {
                        out.add(new Glyph(p, EXPLOSION_SYMBOL, Renderable.PRIORITY_EXPLOSION));
                    }
                }
            }
        }
        return out;
    }

    @Override
    public List<String> hudExtras() {
        Player player = ctx.getPlayer();
        if (player == null) {
            return List.of();
        }
        List<String> extras = new ArrayList<>(List.of(
                "Bomb: " + bombName(player.getSelectedBomb())
                        + " " + player.getActiveBombs() + "/" + player.getBombCapacity(),
                "Range: " + player.getBlastRange(),
                "Remote: " + (player.isRemoteUnlocked() ? "ada" : "-")));
        if (ctx.getConfig().isInstantBomb()) {
            extras.add("INSTAN");
        }
        return extras;
    }

    private static char bombSymbol(BombType type) {
        return switch (type) {
            case NORMAL -> BOMB_SYMBOL;
            case PUMPED -> PUMPED_SYMBOL;
            case REMOTE -> REMOTE_SYMBOL;
        };
    }

    private static String bombName(BombType type) {
        return switch (type) {
            case NORMAL -> "Normal";
            case PUMPED -> "Pumped";
            case REMOTE -> "Remote";
        };
    }

    /** Satu karakter di satu tile; dibuat sementara tiap render. */
    private static final class Glyph implements Renderable {
        private final int x;
        private final int y;
        private final char symbol;
        private final int priority;

        Glyph(Position p, char symbol, int priority) {
            this.x = p.getX();
            this.y = p.getY();
            this.symbol = symbol;
            this.priority = priority;
        }

        @Override public int getX() { return x; }
        @Override public int getY() { return y; }
        @Override public char getSymbol() { return symbol; }
        @Override public int getRenderPriority() { return priority; }
    }
}
