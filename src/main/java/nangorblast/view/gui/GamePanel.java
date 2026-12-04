package nangorblast.view.gui;

import nangorblast.common.Direction;
import nangorblast.view.MapEditorSnapshot;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.util.List;

public class GamePanel extends JPanel {
    static final int TILE = 56;
    static final int HUD_HEIGHT = 92;
    static final int BASE_WIDTH = TILE * 14;
    static final int BASE_HEIGHT = TILE * 10 + HUD_HEIGHT;

    private static final Color NAVY = new Color(0x1E1038);
    private static final Color DEEP = new Color(0x3B1F6B);
    private static final Color SAND = new Color(0xFCE7F3);
    private static final Color GOLD = new Color(0xFFD166);
    private static final Color CORAL = new Color(0xFF5C8A);
    private static final Color MINT = new Color(0x6EE7B7);

    private final transient TilePainter painter = new TilePainter();
    private final Timer animation = new Timer(33, e -> {
        tickAnimation();
        repaint();
    });
    private transient volatile Screen screen = new Screen(Screen.Kind.MENU, null, List.of(), 0, "");
    private double time;

    public GamePanel() {
        setPreferredSize(new Dimension(BASE_WIDTH, BASE_HEIGHT));
        setBackground(NAVY);
    }

    public void show(Screen next) {
        screen = next;
        repaint();
    }

    Screen current() {
        return screen;
    }

    void startAnimation() {
        animation.start();
    }

    void stopAnimation() {
        animation.stop();
    }

    private void tickAnimation() {
        if (screen.kind() == Screen.Kind.GAME || screen.kind() == Screen.Kind.MENU
                || screen.kind() == Screen.Kind.MAP_MAKER) {
            time += 0.033;
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Screen current = screen;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        double scale = Math.min(getWidth() / (double) BASE_WIDTH, getHeight() / (double) BASE_HEIGHT);
        g.translate((getWidth() - BASE_WIDTH * scale) / 2, (getHeight() - BASE_HEIGHT * scale) / 2);
        g.scale(scale, scale);
        g.clipRect(0, 0, BASE_WIDTH, BASE_HEIGHT);
        if (current.world() == null) {
            paintBackdrop(g);
        } else {
            paintHud(g, current.world().hud());
            paintWorld(g, current.world());
        }
        switch (current.kind()) {
            case MENU -> paintMenu(g, current);
            case HELP -> paintHelp(g, current);
            case MAP_SELECT -> paintMapSelect(g, current);
            case MAP_MAKER -> paintMapMaker(g, current);
            case PAUSE -> paintDialog(g, current, "PAUSED", "", GOLD);
            case WIN -> paintDialog(g, current, "KAMU MENANG!", scoreText(current), MINT);
            case LOSE -> paintDialog(g, current, "KAMU KALAH", scoreText(current), CORAL);
            default -> { }
        }
        g.dispose();
    }

    private static String scoreText(Screen screen) {
        return "Score akhir: " + screen.world().hud().score();
    }

    private void paintBackdrop(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x4C1D95), 0, BASE_HEIGHT, new Color(0xF472B6)));
        g.fillRect(0, 0, BASE_WIDTH, BASE_HEIGHT);
        g.setColor(new Color(0xFFE4A3));
        g.fillOval(BASE_WIDTH / 2 - 190, 180, 380, 380);
        g.setColor(new Color(255, 255, 255, 22));
        for (int i = 0; i < 18; i++) {
            double a = i * Math.PI / 9 + time * 0.1;
            g.fillPolygon(new Polygon(
                    new int[]{BASE_WIDTH / 2, (int) (BASE_WIDTH / 2 + Math.cos(a) * 800),
                            (int) (BASE_WIDTH / 2 + Math.cos(a + 0.17) * 800)},
                    new int[]{320, (int) (320 + Math.sin(a) * 800), (int) (320 + Math.sin(a + 0.17) * 800)}, 3));
        }
        for (int i = 0; i < 32; i++) {
            double x = (i * 97 + time * (18 + i % 5 * 6)) % (BASE_WIDTH + 40) - 20;
            double y = (i * 61 + time * (28 + i % 4 * 9)) % (BASE_HEIGHT + 40) - 20;
            painter.petal(g, x, y, time + i);
        }
    }

    private void paintHud(Graphics2D g, Screen.Hud hud) {
        g.setPaint(new GradientPaint(0, 0, DEEP, 0, HUD_HEIGHT, NAVY));
        g.fillRect(0, 0, BASE_WIDTH, HUD_HEIGHT);
        for (int i = 0; i < hud.lives(); i++) {
            painter.heart(g, 18 + i * 30, 14, 24, CORAL);
        }
        g.setFont(font(Font.BOLD, 20));
        g.setColor(GOLD);
        centered(g, "SCORE " + hud.score(), BASE_WIDTH / 2, 34);
        g.setColor(hud.remainingTime() <= 30 ? CORAL : SAND);
        rightAligned(g, formatTime(hud.remainingTime()), BASE_WIDTH - 18, 34);
        g.setFont(font(Font.PLAIN, 15));
        g.setColor(SAND);
        g.drawString(String.join("    ", hud.extras()), 18, 72);
        if (hud.bossMaxHealth() > 0) {
            paintBossBar(g, hud);
        }
    }

    private void paintBossBar(Graphics2D g, Screen.Hud hud) {
        int width = 190;
        int x = BASE_WIDTH - width - 18;
        String label = hud.bossHealth() == 0 ? "BOSS KALAH" : hud.bossVulnerable() ? "BOSS RENTAN!" : "BOSS";
        g.setFont(font(Font.BOLD, 13));
        g.setColor(hud.bossVulnerable() ? MINT : SAND);
        rightAligned(g, label, x - 10, 71);
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(x, 58, width, 16, 10, 10);
        g.setColor(hud.bossVulnerable() ? MINT : CORAL);
        g.fillRoundRect(x, 58, width * hud.bossHealth() / hud.bossMaxHealth(), 16, 10, 10);
    }

    private void paintWorld(Graphics2D g, Screen.World world) {
        double size = Math.min(BASE_WIDTH / (double) world.width(), TILE * 10 / (double) world.height());
        Graphics2D w = (Graphics2D) g.create();
        w.translate(0, HUD_HEIGHT);
        w.scale(size / TILE, size / TILE);
        for (int y = 0; y < world.height(); y++) {
            for (int x = 0; x < world.width(); x++) {
                painter.paintTile(at(w, x, y), world.tileAt(x, y), x, y, time);
            }
        }
        for (Screen.Sprite sprite : world.sprites()) {
            boolean hidden = sprite.symbol() == 'P' && world.hud().invulnerable() && (int) (time * 10) % 2 == 1;
            if (!hidden) {
                painter.paintSprite(at(w, sprite.x(), sprite.y()), sprite.symbol(), world.hud().facing(), time);
            }
        }
        w.dispose();
    }

    private static Graphics2D at(Graphics2D g, int x, int y) {
        Graphics2D tile = (Graphics2D) g.create();
        tile.translate(x * TILE, y * TILE);
        return tile;
    }

    private void paintMenu(Graphics2D g, Screen current) {
        portrait(g, -20, 250, 5.2, 'P');
        portrait(g, BASE_WIDTH - 285, 230, 5.4, 'B');
        g.setFont(font(Font.BOLD | Font.ITALIC, 72));
        g.setColor(NAVY);
        centered(g, "NANGOR BLAST", BASE_WIDTH / 2 + 5, 115);
        g.setColor(Color.WHITE);
        centered(g, "NANGOR BLAST", BASE_WIDTH / 2, 110);
        g.setFont(font(Font.BOLD, 20));
        g.setColor(GOLD);
        centered(g, "~ Blue Resort ~", BASE_WIDTH / 2, 150);
        int top = current.lines().size() > 3 ? 305 : 375;
        paintOptions(g, current, top);
        g.setFont(font(Font.PLAIN, 16));
        g.setColor(SAND);
        centered(g, "W/S atau panah: pilih      Enter: konfirmasi", BASE_WIDTH / 2, BASE_HEIGHT - 30);
    }

    private void paintMapSelect(Graphics2D g, Screen current) {
        g.setColor(new Color(30, 16, 56, 220));
        g.fillRoundRect(60, 25, BASE_WIDTH - 120, BASE_HEIGHT - 50, 36, 36);
        g.setColor(GOLD);
        g.setFont(font(Font.BOLD, 34));
        centered(g, "PILIH MAP", BASE_WIDTH / 2, 78);
        paintOptions(g, current, 155);
        g.setFont(font(Font.PLAIN, 16));
        g.setColor(SAND);
        centered(g, "W/S atau panah: pilih   Enter: mainkan   Esc: kembali", BASE_WIDTH / 2, BASE_HEIGHT - 42);
    }

    private void paintMapMaker(Graphics2D g, Screen current) {
        MapEditorSnapshot snap = current.editor();
        if (snap == null) {
            return;
        }
        g.setPaint(new GradientPaint(0, 0, DEEP, 0, HUD_HEIGHT, NAVY));
        g.fillRect(0, 0, BASE_WIDTH, HUD_HEIGHT);

        g.setFont(font(Font.BOLD, 20));
        g.setColor(GOLD);
        g.drawString("MAP MAKER  [" + snap.currentMapName() + "]", 18, 28);

        g.setFont(font(Font.BOLD, 14));
        g.setColor(snap.valid() ? MINT : CORAL);
        String counts = String.format("P:%d/1  E:%d/5  B:%d/1  X:%d/1  r:%d  %s",
                snap.playerCount(), snap.enemyCount(), snap.bossCount(), snap.exitCount(),
                snap.remoteDetonatorCount(), snap.valid() ? "VALID" : "BELUM VALID");
        rightAligned(g, counts, BASE_WIDTH - 18, 28);

        g.setFont(font(Font.PLAIN, 14));
        g.setColor(SAND);
        String toolLabel = snap.toolLabels().isEmpty()
                ? ""
: snap.toolLabels().get(snap.selectedToolIndex());
        g.drawString("Alat: " + toolLabel, 18, 52);

        String helpLine1 = "WASD/Panah: gerak  [/]: alat  Spasi/Enter: pasang  C: hapus";
        String helpLine2 = "V: validasi  K: simpan  L: muat  N: baru  Esc: menu";
        FontMetrics fm = g.getFontMetrics();
        int rightMargin = 18;
        int x1 = Math.max(18, getWidth() - rightMargin - fm.stringWidth(helpLine1));
        int x2 = Math.max(18, getWidth() - rightMargin - fm.stringWidth(helpLine2));

        g.setColor(GOLD);
        g.drawString(helpLine1, x1, 52);
        g.drawString(helpLine2, x2, 68);

        if (!snap.messages().isEmpty()) {
            String statusMsg = snap.messages().get(0);
            g.setColor(snap.valid() ? MINT : CORAL);
            g.drawString(statusMsg, 18, 74);
        }
        double size = Math.min(BASE_WIDTH / (double) snap.width(), TILE * 10 / (double) snap.height());
        Graphics2D w = (Graphics2D) g.create();
        w.translate(0, HUD_HEIGHT);
        w.scale(size / TILE, size / TILE);
        for (int y = 0; y < snap.height(); y++) {
            for (int x = 0; x < snap.width(); x++) {
                char sym = snap.tileAt(x, y);
                boolean isEntity = sym == 'P' || sym == 'E' || sym == 'B';
                painter.paintTile(at(w, x, y), isEntity ? '.' : sym, x, y, time);
                if (isEntity) {
                    painter.paintSprite(at(w, x, y), sym, Direction.DOWN, time);
                }
                char hidden = snap.hiddenPowerUpAt(x, y);
                if (hidden != ' ') {
                    w.setColor(GOLD);
                    w.setFont(font(Font.BOLD, 13));
                    w.drawString(String.valueOf(hidden), x * TILE + 6, y * TILE + 18);
                }
                if (x == snap.cursorX() && y == snap.cursorY()) {
                    w.setColor(GOLD);
                    w.setStroke(new BasicStroke(4f));
                    w.drawRect(x * TILE + 2, y * TILE + 2, TILE - 4, TILE - 4);
                }
            }
        }
        w.dispose();

        if (snap.mode() != MapEditorSnapshot.Mode.EDIT) {
            paintEditorModal(g, snap);
        }
    }

    private void paintEditorModal(Graphics2D g, MapEditorSnapshot snap) {
        g.setColor(new Color(5, 15, 35, 195));
        g.fillRect(0, HUD_HEIGHT, BASE_WIDTH, BASE_HEIGHT - HUD_HEIGHT);
        g.setColor(DEEP);
        g.fillRoundRect(BASE_WIDTH / 2 - 240, 160, 480, 360, 28, 28);
        g.setColor(GOLD);
        g.setFont(font(Font.BOLD, 28));
        if (snap.mode() == MapEditorSnapshot.Mode.SAVE_PROMPT) {
            centered(g, "SIMPAN MAP", BASE_WIDTH / 2, 215);
            g.setColor(SAND);
            g.setFont(font(Font.PLAIN, 18));
            centered(g, "Nama file:", BASE_WIDTH / 2, 275);
            g.setColor(NAVY);
            g.fillRoundRect(BASE_WIDTH / 2 - 170, 295, 340, 44, 14, 14);
            g.setColor(GOLD);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
            centered(g, snap.filenameInput() + "_.txt", BASE_WIDTH / 2, 325);
            g.setColor(SAND);
            g.setFont(font(Font.PLAIN, 15));
            centered(g, "Enter: simpan   Esc: batal", BASE_WIDTH / 2, 470);
        } else {
            centered(g, "MUAT MAP", BASE_WIDTH / 2, 215);
            int y = 265;
            g.setFont(font(Font.BOLD, 18));
            for (int i = 0; i < Math.min(5, snap.fileOptions().size()); i++) {
                boolean active = i == snap.selectedFileIndex();
                g.setColor(active ? GOLD : SAND);
                centered(g, (active ? "> " : "  ") + snap.fileOptions().get(i), BASE_WIDTH / 2, y);
                y += 38;
            }
            g.setColor(SAND);
            g.setFont(font(Font.PLAIN, 15));
            centered(g, "Enter: muat   Esc: batal", BASE_WIDTH / 2, 475);
        }
    }

    private void portrait(Graphics2D g, int x, int y, double scale, char symbol) {
        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, y);
        p.scale(scale, scale);
        painter.paintSprite(p, symbol, Direction.DOWN, time);
    }

    private void paintHelp(Graphics2D g, Screen current) {
        g.setColor(new Color(30, 16, 56, 215));
        g.fillRoundRect(60, 20, BASE_WIDTH - 120, BASE_HEIGHT - 40, 40, 40);
        g.setColor(GOLD);
        g.setFont(font(Font.BOLD, 36));
        centered(g, "HOW TO PLAY", BASE_WIDTH / 2, 70);
        g.setFont(font(Font.PLAIN, 17));
        g.setColor(SAND);
        centered(g, "Kalahkan 5 enemy dan boss, lalu masuk ke pintu keluar", BASE_WIDTH / 2, 112);
        centered(g, "sebelum nyawa atau waktu habis.", BASE_WIDTH / 2, 136);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        int y = 185;
        for (String line : current.lines()) {
            g.drawString(line, 180, y);
            y += 28;
        }
        g.setFont(font(Font.BOLD, 17));
        g.setColor(GOLD);
        centered(g, "Tekan Enter untuk kembali", BASE_WIDTH / 2, BASE_HEIGHT - 40);
    }

    private void paintDialog(Graphics2D g, Screen current, String title, String subtitle, Color color) {
        g.setColor(new Color(5, 15, 35, 190));
        g.fillRect(0, HUD_HEIGHT, BASE_WIDTH, BASE_HEIGHT - HUD_HEIGHT);
        g.setColor(DEEP);
        g.fillRoundRect(BASE_WIDTH / 2 - 220, 190, 440, 330, 30, 30);
        g.setColor(color);
        g.setFont(font(Font.BOLD, 42));
        centered(g, title, BASE_WIDTH / 2, 255);
        g.setFont(font(Font.PLAIN, 22));
        g.setColor(SAND);
        centered(g, subtitle, BASE_WIDTH / 2, 295);
        paintOptions(g, current, 350);
    }

    private void paintOptions(Graphics2D g, Screen current, int top) {
        g.setFont(font(Font.BOLD, 22));
        int step = current.lines().size() > 4 ? 46 : 52;
        int y = top;
        for (int i = 0; i < current.lines().size(); i++) {
            boolean active = i == current.selected();
            int width = current.kind() == Screen.Kind.MENU ? 130 : (current.kind() == Screen.Kind.MAP_SELECT ? 230 : 160);
            if (active) {
                g.setColor(GOLD);
                g.fillRoundRect(BASE_WIDTH / 2 - width, y - 28, width * 2, 40, 20, 20);
            }
            if (!active && current.kind() == Screen.Kind.MENU) {
                g.setColor(new Color(30, 16, 56, 170));
                g.fillRoundRect(BASE_WIDTH / 2 - 130, y - 28, 260, 40, 20, 20);
            }
            g.setColor(active ? NAVY : SAND);
            centered(g, current.lines().get(i), BASE_WIDTH / 2, y);
            y += step;
        }
        g.setFont(font(Font.BOLD, 16));
        g.setColor(CORAL);
        centered(g, current.message(), BASE_WIDTH / 2, y + 4);
    }

    private static Font font(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    private static void centered(Graphics2D g, String text, int x, int y) {
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, x - metrics.stringWidth(text) / 2, y);
    }

    private static void rightAligned(Graphics2D g, String text, int x, int y) {
        g.drawString(text, x - g.getFontMetrics().stringWidth(text), y);
    }

    static String formatTime(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}
