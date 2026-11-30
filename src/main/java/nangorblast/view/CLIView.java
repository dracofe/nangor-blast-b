package nangorblast.view;

import nangorblast.core.GameContext;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Tampilan terminal. Frame dirakit di memori lalu dicetak sekali: kursor dikembalikan ke pojok
 * kiri atas (bukan clear screen) dan frame yang sama dengan sebelumnya tidak dicetak ulang,
 * sehingga layar tidak berkedip.
 */
public class CLIView implements GameView {
    private static final String ESC = "\033[";
    private static final String RESET = ESC + "0m";

    private final PrintStream out;
    private final boolean color;
    private String lastFrame = "";

    public CLIView() {
        this(System.out, true);
    }

    public CLIView(PrintStream out, boolean color) {
        this.out = out;
        this.color = color;
    }

    @Override
    public void open() {
        out.print(ESC + "?25l" + ESC + "2J" + ESC + "H");
        out.flush();
        lastFrame = "";
    }

    @Override
    public void close() {
        out.print(RESET + ESC + "?25h\n");
        out.flush();
    }

    @Override
    public void render(GameContext ctx, WorldView world) {
        draw(buildGameFrame(ctx, world));
    }

    @Override
    public void showMenu(List<String> options, int selected, String message) {
        List<String> lines = new ArrayList<>();
        lines.add("");
        lines.add(paint("  ==== N A N G O R   B L A S T ====", "1;36"));
        lines.add("");
        for (int i = 0; i < options.size(); i++) {
            lines.add((i == selected ? paint("  > ", "1;33") : "    ") + options.get(i));
        }
        lines.add("");
        lines.add(message == null || message.isEmpty() ? "" : paint("  " + message, "1;31"));
        lines.add("");
        lines.add("  W/S atau panah: pilih    Enter: konfirmasi");
        draw(lines);
    }

    @Override
    public void showHowToPlay(List<String> controlLines) {
        List<String> lines = new ArrayList<>();
        lines.add("");
        lines.add(paint("  ==== HOW TO PLAY ====", "1;36"));
        lines.add("");
        lines.add("  Tujuan : kalahkan semua Normal Enemy dan Boss, lalu capai pintu keluar (X)");
        lines.add("           sebelum nyawa habis atau waktu 0.");
        lines.add("");
        lines.add("  Kontrol:");
        for (String line : controlLines) {
            lines.add("    " + line);
        }
        lines.add("");
        lines.add("  Tekan Enter untuk kembali ke menu.");
        draw(lines);
    }

    @Override
    public void showPause(GameContext ctx, WorldView world, List<String> options, int selected, String message) {
        List<String> lines = buildGameFrame(ctx, world);
        lines.add("");
        lines.add(paint("  ==== PAUSED ====", "1;33"));
        for (int i = 0; i < options.size(); i++) {
            lines.add((i == selected ? paint("  > ", "1;33") : "    ") + options.get(i));
        }
        if (message != null && !message.isEmpty()) {
            lines.add(paint("  " + message, "1;31"));
        }
        draw(lines);
    }

    @Override
    public void showGameOver(GameContext ctx, WorldView world, boolean win, List<String> options, int selected, String message) {
        List<String> lines = buildGameFrame(ctx, world);
        lines.add("");
        lines.add(win ? paint("  ==== KAMU MENANG! ====", "1;32") : paint("  ==== KAMU KALAH ====", "1;31"));
        lines.add("  Score akhir: " + ctx.getScore());
        lines.add("");
        for (int i = 0; i < options.size(); i++) {
            lines.add((i == selected ? paint("  > ", "1;33") : "    ") + options.get(i));
        }
        if (message != null && !message.isEmpty()) {
            lines.add(paint("  " + message, "1;31"));
        }
        draw(lines);
    }

    /** Merakit frame permainan sebagai daftar baris. Dibuat package-visible agar bisa diuji tanpa terminal. */
    List<String> buildGameFrame(GameContext ctx, WorldView world) {
        int w = world.mapWidth();
        int h = world.mapHeight();
        char[][] grid = new char[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                grid[y][x] = world.baseTile(x, y);
            }
        }
        List<Renderable> items = new ArrayList<>(world.renderables());
        items.sort(Comparator.comparingInt(Renderable::getRenderPriority)); // prioritas tinggi digambar terakhir
        for (Renderable r : items) {
            if (r.getX() >= 0 && r.getX() < w && r.getY() >= 0 && r.getY() < h) {
                grid[r.getY()][r.getX()] = r.getSymbol();
            }
        }

        List<String> lines = new ArrayList<>();
        lines.add(paint(" NANGOR BLAST", "1;36"));
        lines.add(" Nyawa: " + world.playerLives() + "   Score: " + ctx.getScore()
                + "   Waktu: " + formatTime(ctx.getRemainingTime()));
        List<String> extras = world.hudExtras();
        if (!extras.isEmpty()) {
            lines.add(" " + String.join("   ", extras));
        }
        String border = " +" + "-".repeat(w * 2) + "+";
        lines.add(border);
        for (int y = 0; y < h; y++) {
            StringBuilder row = new StringBuilder(" |");
            for (int x = 0; x < w; x++) {
                row.append(colorize(grid[y][x])).append(' ');
            }
            lines.add(row.append('|').toString());
        }
        lines.add(border);
        return lines;
    }

    static String formatTime(int totalSeconds) {
        int s = Math.max(0, totalSeconds);
        return String.format("%02d:%02d", s / 60, s % 60);
    }

    private void draw(List<String> lines) {
        String frame = String.join("\n", lines);
        if (frame.equals(lastFrame)) {
            return;
        }
        lastFrame = frame;
        StringBuilder sb = new StringBuilder(ESC + "H");
        for (String line : lines) {
            sb.append(line).append(ESC).append("K\n");
        }
        sb.append(ESC).append('J');
        out.print(sb);
        out.flush();
    }

    private String paint(String text, String code) {
        return color ? ESC + code + "m" + text + RESET : text;
    }

    private String colorize(char c) {
        String code = switch (c) {
            case 'P', '@' -> "1;32";
            case 'E' -> "1;31";
            case 'B' -> "1;33";
            case '*', '!', '~' -> "1;91";
            case 'o', 'O', 'Q' -> "1;35";
            case 'W' -> "34";
            case 'X' -> "1;36";
            case '#' -> "2";
            default -> null;
        };
        return code == null ? String.valueOf(c) : paint(String.valueOf(c), code);
    }
}
