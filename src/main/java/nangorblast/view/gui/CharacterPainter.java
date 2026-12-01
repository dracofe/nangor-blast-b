package nangorblast.view.gui;

import nangorblast.common.Direction;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

class CharacterPainter {
    private static final Color LINE = new Color(0x2B1B3D);
    private static final Color SKIN = new Color(0xFFE3CF);
    private static final Color BLUSH = new Color(255, 120, 130, 120);

    void hero(Graphics2D g, Direction facing, double time) {
        Color hair = new Color(0xFF7EB6);
        Color shade = new Color(0xD94F91);
        double bob = Math.sin(time * 4) * 0.7;
        shadow(g);
        g.translate(0, bob);
        mirrorIfLeft(g, facing);
        scarf(g, time);
        twinTail(g, 12, -1, hair, shade, time);
        twinTail(g, 44, 1, hair, shade, time);
        hairBack(g, hair, shade);
        legs(g, new Color(0x312E81));
        outfit(g, new Color(0x4338CA), new Color(0xF8FAFC));
        if (facing == Direction.UP) {
            backOfHead(g, hair, shade);
            bow(g, new Color(0xFACC15));
            return;
        }
        face(g);
        eyes(g, new Color(0x7C3AED), new Color(0xC4B5FD), lookX(facing), blinking(time));
        mouth(g, false);
        bangs(g, hair, shade);
        bow(g, new Color(0xFACC15));
    }

    void oni(Graphics2D g, double time) {
        Color hair = new Color(0x38BDF8);
        Color shade = new Color(0x0369A1);
        shadow(g);
        g.translate(0, Math.sin(time * 6) * 0.9);
        hairBack(g, hair, shade);
        legs(g, new Color(0x3F1D1D));
        outfit(g, new Color(0xB91C1C), new Color(0xFDE68A));
        face(g);
        eyes(g, new Color(0xEA580C), new Color(0xFDBA74), 0, blinking(time + 1.3));
        angryBrows(g);
        mouth(g, true);
        bangs(g, hair, shade);
        horn(g, 17, 8, -4, new Color(0xFDE68A));
        horn(g, 39, 8, 4, new Color(0xFDE68A));
    }

    void boss(Graphics2D g, double time) {
        Color hair = new Color(0xE5E7F5);
        Color shade = new Color(0x9CA3CF);
        aura(g, time);
        shadow(g);
        g.translate(0, Math.sin(time * 3) * 1.2);
        wing(g, -1, time);
        wing(g, 1, time);
        longHair(g, hair, shade);
        legs(g, new Color(0x18181B));
        outfit(g, new Color(0x27123F), new Color(0xE11D48));
        face(g);
        eyes(g, new Color(0xE11D48), new Color(0xFDA4AF), 0, false);
        angryBrows(g);
        mouth(g, true);
        bangs(g, hair, shade);
        horn(g, 15, 9, -8, new Color(0x3B0764));
        horn(g, 41, 9, 8, new Color(0x3B0764));
        crown(g);
    }

    private static boolean blinking(double time) {
        return time % 3.2 > 3.05;
    }

    private static double lookX(Direction facing) {
        return facing == Direction.RIGHT || facing == Direction.LEFT ? 1.6 : 0;
    }

    private static void mirrorIfLeft(Graphics2D g, Direction facing) {
        if (facing == Direction.LEFT) {
            g.transform(new AffineTransform(-1, 0, 0, 1, 56, 0));
        }
    }

    private void shadow(Graphics2D g) {
        g.setColor(new Color(20, 10, 40, 70));
        g.fill(new Ellipse2D.Double(13, 47, 30, 8));
    }

    private void shape(Graphics2D g, java.awt.Shape shape, Color fill) {
        g.setColor(fill);
        g.fill(shape);
        g.setColor(LINE);
        g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }

    private static Path2D path(double... p) {
        Path2D path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i + 3 < p.length; i += 4) {
            path.quadTo(p[i], p[i + 1], p[i + 2], p[i + 3]);
        }
        path.closePath();
        return path;
    }

    private void hairBack(Graphics2D g, Color hair, Color shade) {
        shape(g, path(9, 23, 8, 2, 28, 2, 48, 2, 47, 23, 48, 35, 43, 39, 28, 33, 13, 39, 8, 35, 9, 23), shade);
        g.setColor(hair);
        g.fill(path(11, 20, 11, 4, 28, 4, 45, 4, 45, 20, 28, 12, 11, 20));
    }

    private void longHair(Graphics2D g, Color hair, Color shade) {
        hairBack(g, hair, shade);
        shape(g, path(10, 21, 1, 38, 8, 53, 15, 49, 18, 36, 14, 27, 10, 21), hair);
        shape(g, path(46, 21, 55, 38, 48, 53, 41, 49, 38, 36, 42, 27, 46, 21), hair);
    }

    private void twinTail(Graphics2D g, double x, int side, Color hair, Color shade, double time) {
        double sway = Math.sin(time * 3 + side) * 1.5;
        shape(g, path(x, 13, x + side * 14, 12, x + side * 10 + sway, 35,
                x + side * 8 + sway, 45, x + side * 3 + sway, 43,
                x + side * 6, 30, x - side, 20, x - side, 16, x, 13), hair);
        g.setColor(shade);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new java.awt.geom.QuadCurve2D.Double(x + side * 3, 17, x + side * 9, 26, x + side * 6 + sway, 40));
    }

    private void legs(Graphics2D g, Color color) {
        shape(g, new java.awt.geom.RoundRectangle2D.Double(20.5, 43, 6, 8, 4, 4), color);
        shape(g, new java.awt.geom.RoundRectangle2D.Double(29.5, 43, 6, 8, 4, 4), color);
    }

    private void outfit(Graphics2D g, Color main, Color trim) {
        shape(g, path(20, 34, 28, 31, 36, 34, 41, 42, 39, 46, 28, 49, 17, 46, 15, 42, 20, 34), main);
        shape(g, path(18, 36, 11, 38, 13, 43, 16, 44, 18, 41, 20, 38, 18, 36), main);
        shape(g, path(38, 36, 45, 38, 43, 43, 40, 44, 38, 41, 36, 38, 38, 36), main);
        g.setColor(SKIN);
        g.fill(new Ellipse2D.Double(11, 40, 5, 5));
        g.fill(new Ellipse2D.Double(40, 40, 5, 5));
        g.setColor(trim);
        Path2D collar = new Path2D.Double();
        collar.moveTo(22, 34);
        collar.lineTo(28, 42);
        collar.lineTo(34, 34);
        collar.closePath();
        g.fill(collar);
    }

    private void scarf(Graphics2D g, double time) {
        double wave = Math.sin(time * 5) * 2;
        shape(g, path(19, 35, 10, 35, 4, 39 + wave, 6, 43, 9, 43 + wave, 14, 39, 20, 39, 20, 37, 19, 35),
                new Color(0xFACC15));
    }

    private void face(Graphics2D g) {
        shape(g, path(13, 20, 13, 8, 28, 8, 43, 8, 43, 20, 43, 31, 28, 37, 13, 31, 13, 20), SKIN);
        g.setColor(BLUSH);
        g.fill(new Ellipse2D.Double(14.5, 28, 6, 3));
        g.fill(new Ellipse2D.Double(35.5, 28, 6, 3));
    }

    private void eyes(Graphics2D g, Color iris, Color light, double look, boolean closed) {
        eye(g, 16.5 + look, iris, light, closed);
        eye(g, 31.5 + look, iris, light, closed);
    }

    private void eye(Graphics2D g, double x, Color iris, Color light, boolean closed) {
        g.setColor(LINE);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (closed) {
            g.draw(new java.awt.geom.QuadCurve2D.Double(x, 24, x + 4, 28, x + 8, 24));
            return;
        }
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(x, 18, 8, 11.5));
        g.setPaint(new GradientPaint(0, 19, iris.darker(), 0, 29, light));
        g.fill(new Ellipse2D.Double(x + 0.8, 18.5, 6.4, 10.6));
        g.setColor(LINE);
        g.fill(new Ellipse2D.Double(x + 2.4, 21, 3.2, 5));
        g.draw(new java.awt.geom.QuadCurve2D.Double(x - 0.8, 21, x + 3.5, 15.6, x + 8.6, 20));
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(x + 1.3, 19, 3, 3.4));
        g.fill(new Ellipse2D.Double(x + 4.6, 25, 1.7, 1.9));
    }

    private void angryBrows(Graphics2D g) {
        g.setColor(LINE);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new java.awt.geom.Line2D.Double(16, 14.8, 24.5, 18));
        g.draw(new java.awt.geom.Line2D.Double(40, 14.8, 31.5, 18));
    }

    private void mouth(Graphics2D g, boolean fang) {
        if (!fang) {
            g.setColor(new Color(0xB4325A));
            g.fill(path(25, 30, 28, 31, 31, 30, 30, 34.5, 28, 34.5, 26, 34.5, 25, 30));
            return;
        }
        g.setColor(new Color(0x7F1D1D));
        g.fill(path(23.5, 30.5, 28, 29, 32.5, 30.5, 31, 34.5, 28, 34.5, 25, 34.5, 23.5, 30.5));
        g.setColor(Color.WHITE);
        g.fill(path(24.5, 30.4, 25.5, 30, 27, 30.2, 26.5, 32, 25.8, 32.6, 25, 31, 24.5, 30.4));
        g.fill(path(31.5, 30.4, 30.5, 30, 29, 30.2, 29.5, 32, 30.2, 32.6, 31, 31, 31.5, 30.4));
    }

    private void bangs(Graphics2D g, Color hair, Color shade) {
        Path2D p = new Path2D.Double();
        p.moveTo(10.5, 25);
        p.curveTo(7, 3, 20, 2, 28, 2);
        p.curveTo(36, 2, 49, 3, 45.5, 25);
        p.lineTo(41.5, 14);
        p.lineTo(38, 18.5);
        p.lineTo(34, 11.5);
        p.lineTo(28.5, 20);
        p.lineTo(24.5, 11.5);
        p.lineTo(18.5, 18.5);
        p.lineTo(15.5, 14);
        p.closePath();
        shape(g, p, hair);
        g.setColor(new Color(255, 255, 255, 150));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new java.awt.geom.QuadCurve2D.Double(17, 8.5, 22, 5, 28, 5));
        g.setColor(shade);
        g.setStroke(new BasicStroke(1f));
        g.draw(new java.awt.geom.Line2D.Double(34, 11.5, 35, 6));
    }

    private void backOfHead(Graphics2D g, Color hair, Color shade) {
        shape(g, path(10, 22, 9, 2, 28, 2, 47, 2, 46, 22, 46, 38, 28, 38, 10, 38, 10, 22), hair);
        g.setColor(shade);
        g.setStroke(new BasicStroke(1.3f));
        for (int x = 18; x <= 38; x += 10) {
            g.draw(new java.awt.geom.QuadCurve2D.Double(28, 6, x, 18, x, 35));
        }
    }

    private void bow(Graphics2D g, Color color) {
        shape(g, path(28, 4, 21, -2, 20, 4, 21, 9, 28, 4), color);
        shape(g, path(28, 4, 35, -2, 36, 4, 35, 9, 28, 4), color);
        shape(g, new Ellipse2D.Double(26, 2, 4, 4), color.darker());
    }

    private void horn(Graphics2D g, double x, double y, double lean, Color color) {
        shape(g, path(x - 4, y, x - 2, y - 6, x + lean, y - 12, x + 4, y - 5, x + 4, y - 1, x, y + 1, x - 4, y), color);
    }

    private void wing(Graphics2D g, int side, double time) {
        double flap = Math.sin(time * 4) * 2;
        double c = 28;
        shape(g, path(c + side * 8, 36, c + side * 18, 22, c + side * 30, 16 + flap,
                c + side * 27, 26, c + side * 30, 34 + flap,
                c + side * 23, 33, c + side * 22, 43, c + side * 16, 38, c + side * 8, 42,
                c + side * 8, 38, c + side * 8, 36), new Color(0x4C1D95));
    }

    private void crown(Graphics2D g) {
        Path2D p = new Path2D.Double();
        p.moveTo(21, 5);
        p.lineTo(20, -4);
        p.lineTo(25, 0);
        p.lineTo(28, -6);
        p.lineTo(31, 0);
        p.lineTo(36, -4);
        p.lineTo(35, 5);
        p.closePath();
        shape(g, p, new Color(0xFACC15));
        g.setColor(new Color(0xE11D48));
        g.fill(new Ellipse2D.Double(26.2, 0.5, 3.6, 3.6));
    }

    private void aura(Graphics2D g, double time) {
        for (int i = 3; i >= 1; i--) {
            double r = 20 + i * 3.5 + Math.sin(time * 4 + i) * 1.5;
            g.setColor(new Color(225, 29, 120, 28));
            g.fill(new Ellipse2D.Double(28 - r, 28 - r, r * 2, r * 2));
        }
    }
}
