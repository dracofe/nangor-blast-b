package nangorblast.view.gui;

import nangorblast.common.Direction;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Path2D;

class TilePainter {
    private static final int T = GamePanel.TILE;
    private static final Color INK = new Color(0x2B1B3D);

    private final CharacterPainter characters = new CharacterPainter();

    void paintTile(Graphics2D g, char symbol, int x, int y, double time) {
        switch (symbol) {
            case '#' -> rock(g);
            case 'D' -> crate(g, x, y);
            case 'R' -> reinforced(g);
            case 'W' -> water(g, x, y, time);
            case 'S' -> lever(g, x, y);
            case 'G' -> gate(g, x, y, true);
            case 'g' -> gate(g, x, y, false);
            case 'H' -> lava(g, x, y, time);
            case 'I' -> ice(g, x, y);
            case 'L' -> laser(g, x, y, time);
            case 'X' -> exit(g, time);
            case '+' -> powerUp(g, x, y, "B+", new Color(0x7C5CFC));
            case 'f' -> powerUp(g, x, y, "R+", new Color(0xF97316));
            case 's' -> powerUp(g, x, y, "S+", new Color(0x0EA5E9));
            case 'r' -> powerUp(g, x, y, "RC", new Color(0xDC2626));
            case 'h' -> {
                floor(g, x, y);
                heart(g, 14, 14, 28, new Color(0xFF4D6D));
            }
            default -> floor(g, x, y);
        }
        g.dispose();
    }

    void paintSprite(Graphics2D g, char symbol, Direction facing, double time) {
        switch (symbol) {
            case 'P' -> characters.hero(g, facing, time);
            case 'E' -> characters.oni(g, time);
            case 'B' -> characters.boss(g, time);
            case 'o' -> bomb(g, new Color(0x4C3A78), 15, time);
            case 'O' -> bomb(g, new Color(0xBE185D), 20, time);
            case 'Q' -> remoteBomb(g, time);
            case '*' -> blast(g, time);
            case '!' -> warning(g, time);
            case '~' -> wave(g, time);
            default -> { }
        }
        g.dispose();
    }

    private void floor(Graphics2D g, int x, int y) {
        g.setColor((x + y) % 2 == 0 ? new Color(0xF7E8F3) : new Color(0xEFDDEE));
        g.fillRect(0, 0, T + 1, T + 1);
        g.setColor(new Color(0xE2C6DF));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(3, 3, T - 6, T - 6, 8, 8);
        if ((x * 7 + y * 13) % 5 == 0) {
            petal(g, 14 + x * 11 % 26, 16 + y * 7 % 22, x + y);
        }
    }

    void petal(Graphics2D g, double x, double y, double angle) {
        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, y);
        p.rotate(angle);
        p.setColor(new Color(0xFF9EC7));
        Path2D shape = new Path2D.Double();
        shape.moveTo(0, -6);
        shape.curveTo(6, -4, 5, 4, 1.5, 6);
        shape.lineTo(0, 4);
        shape.lineTo(-1.5, 6);
        shape.curveTo(-5, 4, -6, -4, 0, -6);
        p.fill(shape);
        p.dispose();
    }

    private void rock(Graphics2D g) {
        g.setColor(new Color(0x2E1F4F));
        g.fillRect(0, 0, T + 1, T + 1);
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x7C5CBF), 0, T, new Color(0x4A3480)));
        g.fillRoundRect(2, 2, T - 4, T - 10, 12, 12);
        g.setColor(new Color(0xA78BDA));
        g.setStroke(new BasicStroke(2.5f));
        g.drawLine(10, 8, T - 12, 8);
        g.setColor(new Color(0x9B7FD1));
        g.fillPolygon(new Polygon(new int[]{28, 36, 28, 20}, new int[]{16, 25, 34, 25}, 4));
    }

    private void crate(Graphics2D g, int x, int y) {
        floor(g, x, y);
        g.setColor(new Color(0x7A3B12));
        g.fillRoundRect(5, 6, T - 10, T - 11, 8, 8);
        g.setPaint(new java.awt.GradientPaint(0, 8, new Color(0xFFC46B), 0, T, new Color(0xE08A2E)));
        g.fillRoundRect(7, 8, T - 14, T - 15, 6, 6);
        g.setColor(new Color(0xE11D48));
        g.fillRect(24, 8, 8, T - 15);
        g.fillRect(7, 24, T - 14, 8);
        g.setColor(new Color(0xFDE68A));
        g.fillPolygon(star(28, 28, 9, 4));
    }

    static Polygon star(int cx, int cy, double outer, double inner) {
        Polygon p = new Polygon();
        for (int i = 0; i < 10; i++) {
            double r = i % 2 == 0 ? outer : inner;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            p.addPoint((int) Math.round(cx + Math.cos(a) * r), (int) Math.round(cy + Math.sin(a) * r));
        }
        return p;
    }

    private void reinforced(Graphics2D g) {
        rock(g);
        g.setColor(new Color(0xFDE68A));
        g.setStroke(new BasicStroke(4));
        g.drawRoundRect(7, 7, T - 14, T - 14, 8, 8);
    }

    private void water(Graphics2D g, int x, int y, double time) {
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x22D3EE), T, T, new Color(0x818CF8)));
        g.fillRect(0, 0, T + 1, T + 1);
        for (int i = 0; i < 4; i++) {
            double phase = (time * 0.5 + i * 0.27 + (x * 3 + y * 5) * 0.13) % 1;
            g.setColor(new Color(255, 255, 255, (int) (200 * Math.sin(phase * Math.PI))));
            int px = 10 + (i * 13 + x * 5) % 36;
            int py = (int) (T - 8 - phase * 40);
            g.fillPolygon(new Polygon(new int[]{px, px + 3, px, px - 3}, new int[]{py - 5, py, py + 5, py}, 4));
        }
    }

    private void lever(Graphics2D g, int x, int y) {
        floor(g, x, y);
        g.setColor(new Color(0x7C3AED));
        g.setStroke(new BasicStroke(3));
        g.drawOval(8, 8, T - 16, T - 16);
        g.setColor(new Color(0xDDD6FE));
        g.fillOval(13, 13, T - 26, T - 26);
        g.setColor(new Color(0x7C3AED));
        g.fillPolygon(star(28, 28, 13, 5));
    }

    private void gate(Graphics2D g, int x, int y, boolean closed) {
        floor(g, x, y);
        g.setColor(new Color(0xC81E3A));
        g.fillRect(6, 10, 7, T - 10);
        g.fillRect(T - 13, 10, 7, T - 10);
        g.fillRect(0, 4, T, 8);
        g.fillRect(6, 17, T - 12, 5);
        if (closed) {
            g.setColor(new Color(168, 85, 247, 170));
            g.fillRect(13, 22, T - 26, T - 22);
            g.setColor(new Color(0xFDE68A));
            g.fillRect(20, 26, 16, 22);
            g.setColor(new Color(0xC81E3A));
            g.setStroke(new BasicStroke(2.5f));
            g.drawLine(24, 31, 32, 43);
            g.drawLine(32, 31, 24, 43);
        }
    }

    private void lava(Graphics2D g, int x, int y, double time) {
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(0xDC2626), T, T, new Color(0xF97316)));
        g.fillRect(0, 0, T + 1, T + 1);
        g.setColor(new Color(0xFDE047));
        int pulse = (int) (Math.sin(time * 4 + x + y) * 3);
        g.fillOval(12, 14 + pulse, 14, 10);
        g.fillOval(30, 30 - pulse, 16, 12);
    }

    private void ice(Graphics2D g, int x, int y) {
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(0xBAE6FD), T, T, new Color(0x67E8F9)));
        g.fillRect(0, 0, T + 1, T + 1);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(10, 14, 24, 28);
        g.drawLine(28, 12, 44, 28);
        g.drawLine(14, 38, 34, 46);
    }

    private void laser(Graphics2D g, int x, int y, double time) {
        floor(g, x, y);
        g.setColor(new Color(0x3B0764));
        g.fillRect(4, 22, 8, 12);
        g.fillRect(T - 12, 22, 8, 12);
        g.setColor((int) (time * 8) % 2 == 0 ? new Color(0xF43F5E) : new Color(0xFB7185));
        g.setStroke(new BasicStroke(4f));
        g.drawLine(12, 28, T - 12, 28);
    }

    private void exit(Graphics2D g, double time) {
        g.setColor(new Color(0x1E1038));
        g.fillRect(0, 0, T + 1, T + 1);
        for (int i = 0; i < 4; i++) {
            g.setColor(new Color[]{new Color(0x6D28D9), new Color(0xDB2777), new Color(0xF9A8D4), Color.WHITE}[i]);
            double r = 25 - i * 6 + Math.sin(time * 4 + i) * 1.5;
            g.fill(new java.awt.geom.Ellipse2D.Double(28 - r * 0.8, 28 - r, r * 1.6, r * 2));
        }
    }

    private void powerUp(Graphics2D g, int x, int y, String label, Color color) {
        floor(g, x, y);
        g.setColor(new Color(0xFFFBEB));
        g.fillPolygon(star(28, 28, 27, 14));
        g.setColor(color);
        g.fillOval(12, 12, T - 24, T - 24);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.drawString(label, 28 - g.getFontMetrics().stringWidth(label) / 2, 34);
    }

    void heart(Graphics2D g, int x, int y, int size, Color color) {
        Path2D path = new Path2D.Double();
        path.moveTo(x + size / 2.0, y + size * 0.95);
        path.curveTo(x - size * 0.35, y + size * 0.45, x + size * 0.1, y - size * 0.2, x + size / 2.0, y + size * 0.25);
        path.curveTo(x + size * 0.9, y - size * 0.2, x + size * 1.35, y + size * 0.45, x + size / 2.0, y + size * 0.95);
        g.setColor(color);
        g.fill(path);
    }

    private void shadow(Graphics2D g) {
        g.setColor(new Color(20, 10, 40, 60));
        g.fillOval(11, T - 14, T - 22, 10);
    }

    private void bomb(Graphics2D g, Color color, int base, double time) {
        shadow(g);
        int radius = base + (int) Math.round(Math.sin(time * 8) * 2);
        g.setColor(INK);
        g.fillOval(28 - radius - 2, 31 - radius - 2, radius * 2 + 4, radius * 2 + 4);
        g.setColor(color);
        g.fillOval(28 - radius, 31 - radius, radius * 2, radius * 2);
        g.setColor(Color.WHITE);
        g.fillOval(19, 25, 8, 11);
        g.fillOval(30, 25, 8, 11);
        g.setColor(INK);
        g.fillOval(22, 28, 5, 7);
        g.fillOval(31, 28, 5, 7);
        g.setColor(new Color(255, 120, 150, 180));
        g.fillOval(15, 36, 6, 3);
        g.fillOval(36, 36, 6, 3);
        g.setColor(new Color(0xFDE68A));
        g.setStroke(new BasicStroke(3));
        g.drawLine(33, 31 - radius + 2, 39, 9);
        g.setColor((int) (time * 10) % 2 == 0 ? new Color(0xFDE047) : new Color(0xFB7185));
        g.fillPolygon(star(40, 8, 8, 3));
    }

    private void remoteBomb(Graphics2D g, double time) {
        bomb(g, new Color(0x0E7490), 15, time);
        g.setColor(INK);
        g.setStroke(new BasicStroke(2.5f));
        g.drawArc(8, 8, 40, 36, 20, 140);
        g.setColor((int) (time * 3) % 2 == 0 ? new Color(0xEF4444) : new Color(0x7F1D1D));
        g.fillOval(4, 22, 9, 13);
        g.fillOval(43, 22, 9, 13);
    }

    private void blast(Graphics2D g, double time) {
        Polygon burst = new Polygon();
        Polygon core = new Polygon();
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12 + time * 2;
            double r = i % 2 == 0 ? 31 : 21;
            burst.addPoint((int) (28 + Math.cos(a) * r), (int) (28 + Math.sin(a) * r));
            core.addPoint((int) (28 + Math.cos(a) * r * 0.65), (int) (28 + Math.sin(a) * r * 0.65));
        }
        g.setColor(new Color(0xF43F8E));
        g.fillPolygon(burst);
        g.setColor(new Color(0xFDE047));
        g.fillPolygon(core);
        g.setColor(Color.WHITE);
        g.fillPolygon(star(28, 28, 13 + Math.sin(time * 20) * 2, 6));
    }

    private void warning(Graphics2D g, double time) {
        float alpha = (float) (0.45 + 0.2 * Math.sin(time * 12));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g.setColor(new Color(0xE11D48));
        g.fillRect(2, 2, T - 4, T - 4);
        g.setComposite(AlphaComposite.SrcOver);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD | Font.ITALIC, 32));
        g.drawString("!", 28 - g.getFontMetrics().stringWidth("!") / 2, 40);
    }

    private void wave(Graphics2D g, double time) {
        g.setColor(new Color(76, 5, 120, 200));
        g.fillRect(0, 0, T, T);
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int shift = (int) (Math.sin(time * 14) * 3);
        for (int i = 0; i < 3; i++) {
            g.setColor(new Color[]{new Color(0xE879F9), new Color(0xF0ABFC), Color.WHITE}[i]);
            g.drawLine(8 + i * 16 + shift, T - 8, 18 + i * 14 + shift, 8);
        }
    }
}
