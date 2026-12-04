package nangorblast.view;

import nangorblast.core.GameContext;
import nangorblast.support.Ctx;
import nangorblast.support.FakeWorld;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CLIViewTest {
    private record Item(int x, int y, char sym, int prio) implements Renderable {
        public int getX() { return x; }
        public int getY() { return y; }
        public char getSymbol() { return sym; }
        public int getRenderPriority() { return prio; }
    }

    private static CLIView view(ByteArrayOutputStream buf) {
        return new CLIView(new PrintStream(buf, true), false);
    }

    @Test
    void formatsTimeAsMinutesSeconds() {
        assertEquals("05:00", CLIView.formatTime(300));
        assertEquals("00:09", CLIView.formatTime(9));
        assertEquals("00:00", CLIView.formatTime(-4));
    }

    @Test
    void higherPriorityWinsOnSameTile() {
        GameContext ctx = Ctx.make();
        FakeWorld world = new FakeWorld(6, 5);
        world.items.add(new Item(2, 2, 'E', Renderable.PRIORITY_ENEMY));
        world.items.add(new Item(2, 2, 'P', Renderable.PRIORITY_PLAYER));
        world.items.add(new Item(2, 2, 'o', Renderable.PRIORITY_BOMB));
        world.items.add(new Item(3, 2, 'o', Renderable.PRIORITY_BOMB));
        world.items.add(new Item(3, 2, '*', Renderable.PRIORITY_EXPLOSION));
        List<String> frame = view(new ByteArrayOutputStream()).buildGameFrame(ctx, world);
        String row = frame.stream().filter(l -> l.startsWith(" |")).skip(2).findFirst().orElseThrow();
        assertTrue(row.contains("P *"), row); // P menimpa E dan bomb, * menimpa bomb
        assertFalse(row.contains("E"));
    }

    @Test
    void frameShowsHudAndIgnoresOutOfRangeObjects() {
        GameContext ctx = Ctx.make();
        FakeWorld world = new FakeWorld(5, 4);
        ctx.setScore(250);
        ctx.setRemainingTime(65);
        world.items.add(new Item(99, 99, 'Z', 10));
        List<String> frame = view(new ByteArrayOutputStream()).buildGameFrame(ctx, world);
        String joined = String.join("\n", frame);
        assertTrue(joined.contains("Score: 250"));
        assertTrue(joined.contains("01:05"));
        assertFalse(joined.contains("Z"));
        assertEquals(8, frame.size(), "judul+HUD+2 border+4 baris map");
    }

    @Test
    void identicalFrameIsNotRedrawn() {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        CLIView v = view(buf);
        GameContext ctx = Ctx.make();
        FakeWorld world = new FakeWorld(5, 4);
        v.render(ctx, world);
        int first = buf.size();
        v.render(ctx, world);
        assertEquals(first, buf.size(), "frame sama tidak digambar ulang");
        ctx.setScore(10);
        v.render(ctx, world);
        assertTrue(buf.size() > first);
    }

    @Test
    void menuShowsSelectionAndMessage() {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        view(buf).showMenu(List.of("Start Game", "Exit"), 1, "Input tidak valid");
        String out = buf.toString();
        assertTrue(out.contains("> Exit"));
        assertTrue(out.contains("Input tidak valid"));
    }

    @Test
    void mapSelectAndMapMakerRenderCleanly() {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        CLIView cli = view(buf);
        cli.showMapSelect(List.of("default-map.txt [VALID]"), 0, "default-map.txt", "");
        assertTrue(buf.toString().contains("PILIH MAP"));
        assertTrue(buf.toString().contains("> default-map.txt [VALID]"));

        buf.reset();
        String grid = "#".repeat(14) + ("#" + ".".repeat(12) + "#").repeat(8) + "#".repeat(14);
        String hidden = " ".repeat(140);
        MapEditorSnapshot snap = new MapEditorSnapshot(
                14, 10, grid, hidden, 1, 1, List.of("Walkable (.)"), 0, "desc",
                1, 5, 1, 1, 1, MapEditorSnapshot.Mode.EDIT, List.of(), 0, "", "custom-map-1",
                true, List.of("Map VALID!"));
        cli.showMapMaker(snap);
        String editorOut = buf.toString();
        assertTrue(editorOut.contains("MAP MAKER (14x10)"));
        assertTrue(editorOut.contains("[.]"));
        assertTrue(editorOut.contains("Map VALID!"));
    }
}
