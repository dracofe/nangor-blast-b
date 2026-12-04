package nangorblast.view.gui;

import nangorblast.common.Direction;
import nangorblast.view.MapEditorSnapshot;

import java.util.List;

public record Screen(Kind kind, World world, List<String> lines, int selected, String message,
                     MapEditorSnapshot editor) {
    public enum Kind {
        MENU, HELP, MAP_SELECT, MAP_MAKER, GAME, PAUSE, WIN, LOSE
    }

    public Screen(Kind kind, World world, List<String> lines, int selected, String message) {
        this(kind, world, lines, selected, message, null);
    }

    public Screen {
        lines = List.copyOf(lines);
        message = message == null ? "" : message;
    }

    public record Sprite(int x, int y, char symbol) {
    }

    public record World(int width, int height, String tiles, List<Sprite> sprites, Hud hud) {
        public World {
            sprites = List.copyOf(sprites);
        }

        public char tileAt(int x, int y) {
            return tiles.charAt(y * width + x);
        }
    }

    public record Hud(int lives, int score, int remainingTime, List<String> extras,
                      boolean invulnerable, Direction facing, int bossHealth, int bossMaxHealth, boolean bossVulnerable) {
        public Hud {
            extras = List.copyOf(extras);
        }
    }
}
