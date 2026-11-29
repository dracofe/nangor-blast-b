package nangorblast.support;

import nangorblast.view.Renderable;
import nangorblast.view.WorldView;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** WorldView palsu yang bisa diatur dari tes. */
public class FakeWorld implements WorldView {
    public volatile int lives = 3;
    public volatile boolean atExit;
    public final int width;
    public final int height;
    public final char[][] tiles;
    public final List<Renderable> items = new CopyOnWriteArrayList<>();
    public volatile List<String> hud = List.of();

    public FakeWorld() {
        this(6, 5);
    }

    public FakeWorld(int w, int h) {
        width = w;
        height = h;
        tiles = new char[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                tiles[y][x] = (x == 0 || y == 0 || x == w - 1 || y == h - 1) ? '#' : '.';
            }
        }
    }

    @Override public int playerLives() { return lives; }
    @Override public boolean playerAtExit() { return atExit; }
    @Override public int mapWidth() { return width; }
    @Override public int mapHeight() { return height; }
    @Override public char baseTile(int x, int y) { return tiles[y][x]; }
    @Override public List<Renderable> renderables() { return List.copyOf(items); }
    @Override public List<String> hudExtras() { return hud; }
}
