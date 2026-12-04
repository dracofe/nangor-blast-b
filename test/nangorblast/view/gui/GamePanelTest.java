package nangorblast.view.gui;

import nangorblast.common.Direction;
import nangorblast.core.GameContext;
import nangorblast.support.Ctx;
import nangorblast.support.FakeWorld;
import nangorblast.view.MapEditorSnapshot;
import nangorblast.view.Renderable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GamePanelTest {
    private record Item(int getX, int getY, char getSymbol, int getRenderPriority) implements Renderable {
    }

    private static int[] paint(Screen screen, int width, int height) {
        GamePanel panel = new GamePanel();
        panel.setSize(width, height);
        panel.show(screen);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.paint(g);
        g.dispose();
        return image.getRGB(0, 0, width, height, null, 0, width);
    }

    private static Screen game(String tiles, List<Screen.Sprite> sprites) {
        Screen.Hud hud = new Screen.Hud(3, 0, 300, List.of(), false, Direction.DOWN, 8, 8, false);
        return new Screen(Screen.Kind.GAME, new Screen.World(1, 1, tiles, sprites, hud), List.of(), -1, "");
    }

    @ParameterizedTest
    @ValueSource(chars = {'#', 'D', 'R', 'W', 'S', 'G', 'g', 'H', 'I', 'L', 'X', '+', 'f', 's', 'r', 'h'})
    void everyTileLooksDifferentFromFloor(char symbol) {
        assertFalse(Arrays.equals(paint(game(".", List.of()), 400, 350),
                paint(game(String.valueOf(symbol), List.of()), 400, 350)));
    }

    @ParameterizedTest
    @ValueSource(chars = {'P', 'E', 'B', 'o', 'O', 'Q', '*', '!', '~'})
    void everySpriteIsDrawn(char symbol) {
        assertFalse(Arrays.equals(paint(game(".", List.of()), 400, 350),
                paint(game(".", List.of(new Screen.Sprite(0, 0, symbol))), 400, 350)));
    }

    @ParameterizedTest
    @EnumSource(Screen.Kind.class)
    void everyScreenPaintsAtAnySize(Screen.Kind kind) {
        Screen.World world = kind == Screen.Kind.MENU || kind == Screen.Kind.HELP
                ? null : game(".", List.of()).world();
        Screen screen = new Screen(kind, world, List.of("A", "B"), 0, null);
        assertDoesNotThrow(() -> paint(screen, 784, 652));
        assertDoesNotThrow(() -> paint(screen, 1, 1));
        assertDoesNotThrow(() -> paint(screen, 1600, 300));
    }

    @Test
    void snapshotDoesNotChangeWithWorld() {
        GameContext ctx = Ctx.make();
        FakeWorld world = new FakeWorld(5, 4);
        world.items.add(new Item(2, 2, 'P', Renderable.PRIORITY_PLAYER));
        world.items.add(new Item(2, 2, 'o', Renderable.PRIORITY_BOMB));
        world.items.add(new Item(5, 1, 'E', 1));
        world.items.add(new Item(1, 4, 'E', 1));
        world.items.add(new Item(-1, 1, 'E', 1));
        world.items.add(new Item(1, -1, 'E', 1));
        Screen.World snapshot = ScreenFactory.world(ctx, world);
        world.items.clear();
        world.tiles[1][1] = 'W';
        world.lives = 1;
        assertEquals(List.of(new Screen.Sprite(2, 2, 'o'), new Screen.Sprite(2, 2, 'P')), snapshot.sprites());
        assertEquals('.', snapshot.tileAt(1, 1));
        assertEquals(3, snapshot.hud().lives());
    }

    @Test
    void timeIsFormatted() {
        assertEquals("05:00", GamePanel.formatTime(300));
        assertEquals("00:09", GamePanel.formatTime(9));
    }

    @ParameterizedTest
    @EnumSource(value = Direction.class, names = {"UP", "LEFT", "RIGHT"})
    void heroTurnsWithDirection(Direction direction) {
        Screen down = game(".", List.of(new Screen.Sprite(0, 0, 'P')));
        Screen.Hud hud = new Screen.Hud(3, 0, 300, List.of(), false, direction, 8, 8, false);
        Screen turned = new Screen(Screen.Kind.GAME,
                new Screen.World(1, 1, ".", down.world().sprites(), hud), List.of(), -1, "");
        assertFalse(Arrays.equals(paint(down, 784, 652), paint(turned, 784, 652)));
    }

    @Test
    void mapMakerScreenPaintsWithEditorSnapshot() {
        String grid = "#".repeat(14) + ("#" + ".".repeat(12) + "#").repeat(8) + "#".repeat(14);
        String hidden = " ".repeat(140);
        MapEditorSnapshot snap = new MapEditorSnapshot(
                14, 10, grid, hidden, 1, 1, List.of("Walkable (.)"), 0, "desc",
                1, 5, 1, 1, 1, MapEditorSnapshot.Mode.EDIT, List.of(), 0, "", "custom-map-1",
                true, List.of("Map VALID!"));
        Screen screen = new Screen(Screen.Kind.MAP_MAKER, null, List.of(), -1, "", snap);
        assertDoesNotThrow(() -> paint(screen, 784, 652));
    }
}
