package com.mycompany.lab_10.view.component;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Small vector icon set drawn with Java2D so no image files are needed.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class Icons {

    /** Available glyphs. */
    public enum Glyph {
        PLUS, DASHBOARD, CALENDAR, CALENDAR_CHECK, PULSE, BUILDING, CHART, USERS, LOGOUT, BELL,
        SEARCH, WRENCH, CLIPBOARD, PLUS_CIRCLE, UPLOAD, DOWNLOAD, ALERT, EYE, TREND
    }

    private Icons() {
    }

    /**
     * Creates an icon.
     *
     * @param glyph the shape
     * @param size  width and height in pixels
     * @param color stroke colour
     * @return the icon
     */
    public static Icon of(Glyph glyph, int size, Color color) {
        return new GlyphIcon(glyph, size, color);
    }

    private static final class GlyphIcon implements Icon {

        private final Glyph glyph;
        private final int size;
        private final Color color;

        GlyphIcon(Glyph glyph, int size, Color color) {
            this.glyph = glyph;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.scale(size / 16.0, size / 16.0);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2);
            g2.dispose();
        }

        private void line(Graphics2D g, double x1, double y1, double x2, double y2) {
            g.draw(new java.awt.geom.Line2D.Double(x1, y1, x2, y2));
        }

        private void poly(Graphics2D g, double... p) {
            Path2D path = new Path2D.Double();
            path.moveTo(p[0], p[1]);
            for (int i = 2; i < p.length; i += 2) {
                path.lineTo(p[i], p[i + 1]);
            }
            g.draw(path);
        }

        private void box(Graphics2D g, double x, double y, double w, double h, double r) {
            g.draw(new RoundRectangle2D.Double(x, y, w, h, r, r));
        }

        private void draw(Graphics2D g) {
            switch (glyph) {
                case PLUS -> {
                    line(g, 8, 3, 8, 13);
                    line(g, 3, 8, 13, 8);
                }
                case DASHBOARD -> {
                    box(g, 1.5, 1.5, 5, 5, 1);
                    box(g, 9.5, 1.5, 5, 5, 1);
                    box(g, 1.5, 9.5, 5, 5, 1);
                    box(g, 9.5, 9.5, 5, 5, 1);
                }
                case CALENDAR, CALENDAR_CHECK -> {
                    box(g, 1.5, 3, 13, 11.5, 2);
                    line(g, 1.5, 6.5, 14.5, 6.5);
                    line(g, 5, 1.5, 5, 4.5);
                    line(g, 11, 1.5, 11, 4.5);
                    if (glyph == Glyph.CALENDAR_CHECK) {
                        poly(g, 5, 10.5, 7, 12.3, 11, 8.7);
                    }
                }
                case PULSE -> poly(g, 1, 8, 4, 8, 6, 3, 9, 13, 11, 8, 15, 8);
                case BUILDING -> {
                    g.draw(new RoundRectangle2D.Double(3, 1.5, 10, 13, 1.5, 1.5));
                    line(g, 6, 5, 6.1, 5);
                    line(g, 10, 5, 10.1, 5);
                    line(g, 6, 8, 6.1, 8);
                    line(g, 10, 8, 10.1, 8);
                    line(g, 6.5, 14.5, 6.5, 11.5);
                    line(g, 9.5, 14.5, 9.5, 11.5);
                    line(g, 6.5, 11.5, 9.5, 11.5);
                }
                case CHART -> {
                    g.fill(new RoundRectangle2D.Double(2, 8, 3, 6.5, 1, 1));
                    g.fill(new RoundRectangle2D.Double(6.5, 4.5, 3, 10, 1, 1));
                    g.fill(new RoundRectangle2D.Double(11, 1.5, 3, 13, 1, 1));
                }
                case USERS -> {
                    g.draw(new Ellipse2D.Double(5, 1.5, 6, 6));
                    g.draw(new Arc2D.Double(2.5, 9.5, 11, 11, 0, 180, Arc2D.OPEN));
                }
                case LOGOUT -> {
                    poly(g, 6.5, 2, 2, 2, 2, 14, 6.5, 14);
                    line(g, 6, 8, 14, 8);
                    poly(g, 11, 5, 14, 8, 11, 11);
                }
                case BELL -> {
                    g.draw(new Arc2D.Double(3.5, 1.5, 9, 9, 0, 180, Arc2D.OPEN));
                    poly(g, 3.5, 6, 3.5, 9, 2, 12, 14, 12, 12.5, 9, 12.5, 6);
                    line(g, 6.8, 14.5, 9.2, 14.5);
                }
                case SEARCH -> {
                    g.draw(new Ellipse2D.Double(2, 2, 8.5, 8.5));
                    line(g, 9.2, 9.2, 14, 14);
                }
                case WRENCH -> {
                    g.draw(new Ellipse2D.Double(1.5, 1.5, 6, 6));
                    line(g, 6.5, 6.5, 14, 14);
                }
                case CLIPBOARD -> {
                    box(g, 3, 2.5, 10, 12, 2);
                    line(g, 6, 1.5, 10, 1.5);
                    line(g, 5.5, 7, 10.5, 7);
                    line(g, 5.5, 10.5, 10.5, 10.5);
                }
                case PLUS_CIRCLE -> {
                    g.draw(new Ellipse2D.Double(1.5, 1.5, 13, 13));
                    line(g, 8, 5, 8, 11);
                    line(g, 5, 8, 11, 8);
                }
                case UPLOAD -> {
                    line(g, 8, 11, 8, 2);
                    poly(g, 4.5, 5.5, 8, 2, 11.5, 5.5);
                    poly(g, 2, 10, 2, 14, 14, 14, 14, 10);
                }
                case DOWNLOAD -> {
                    line(g, 8, 2, 8, 11);
                    poly(g, 4.5, 7.5, 8, 11, 11.5, 7.5);
                    poly(g, 2, 10, 2, 14, 14, 14, 14, 10);
                }
                case ALERT -> {
                    g.draw(new Ellipse2D.Double(1.5, 1.5, 13, 13));
                    line(g, 8, 4.8, 8, 8.5);
                    line(g, 8, 11, 8.1, 11);
                }
                case EYE -> {
                    Path2D p = new Path2D.Double();
                    p.moveTo(1, 8);
                    p.quadTo(8, -1, 15, 8);
                    p.quadTo(8, 17, 1, 8);
                    g.draw(p);
                    g.draw(new Ellipse2D.Double(6, 6, 4, 4));
                }
                case TREND -> {
                    poly(g, 1.5, 12, 5.5, 8, 8, 10, 14, 3.5);
                    poly(g, 10.5, 3.5, 14, 3.5, 14, 7);
                }
                default -> {
                }
            }
        }
    }
}
