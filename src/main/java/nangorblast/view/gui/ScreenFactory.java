package nangorblast.view.gui;

import nangorblast.common.Direction;
import nangorblast.core.GameContext;
import nangorblast.enemy.boss.BossEnemy;
import nangorblast.view.Renderable;
import nangorblast.view.WorldView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class ScreenFactory {
    private ScreenFactory() {
    }

    static Screen.World world(GameContext ctx, WorldView view) {
        int width = view.mapWidth();
        int height = view.mapHeight();
        StringBuilder tiles = new StringBuilder(width * height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles.append(view.baseTile(x, y));
            }
        }
        List<Renderable> items = new ArrayList<>(view.renderables());
        items.sort(Comparator.comparingInt(Renderable::getRenderPriority));
        List<Screen.Sprite> sprites = new ArrayList<>();
        for (Renderable item : items) {
            if (item.getX() >= 0 && item.getX() < width && item.getY() >= 0 && item.getY() < height) {
                sprites.add(new Screen.Sprite(item.getX(), item.getY(), item.getSymbol()));
            }
        }
        return new Screen.World(width, height, tiles.toString(), sprites, hud(ctx, view));
    }

    private static Screen.Hud hud(GameContext ctx, WorldView view) {
        BossEnemy boss = ctx.getEnemyManager() == null ? null : ctx.getEnemyManager().getBoss();
        boolean invulnerable = ctx.getPlayer() != null && ctx.getPlayer().isInvulnerable();
        return new Screen.Hud(view.playerLives(), ctx.getScore(), ctx.getRemainingTime(), view.hudExtras(),
                invulnerable,
                ctx.getPlayer() == null ? Direction.DOWN : ctx.getPlayer().getDirection(),
                boss == null ? 0 : boss.getHealth(),
                boss == null ? 0 : boss.getMaxHealth(),
                boss != null && boss.isVulnerable());
    }
}
