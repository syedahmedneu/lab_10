package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;

/**
 * Static helpers for building labels, layouts and form rows consistently.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class Ui {

    private Ui() {
    }

    /**
     * Creates a styled label.
     *
     * @param text  label text
     * @param font  font
     * @param color text colour
     * @return the label
     */
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /**
     * @param text text
     * @return card heading label
     */
    public static JLabel heading(String text) {
        return label(text, Theme.font(Font.BOLD, 15), Theme.TEXT);
    }

    /**
     * @param text text
     * @return regular body label
     */
    public static JLabel body(String text) {
        return label(text, Theme.font(Font.PLAIN, 13), Theme.TEXT);
    }

    /**
     * @param text text
     * @return muted caption label
     */
    public static JLabel muted(String text) {
        return label(text, Theme.font(Font.PLAIN, 12), Theme.TEXT_MUTED);
    }

    /**
     * @param text text
     * @return small bold form-field label
     */
    public static JLabel fieldLabel(String text) {
        return label(text, Theme.font(Font.BOLD, 12), Theme.SECONDARY);
    }

    /**
     * @param text text
     * @return monospaced label for ids, times and money
     */
    public static JLabel mono(String text) {
        return label(text, Theme.mono(Font.PLAIN, 12), Theme.TEXT);
    }

    /**
     * @param layout layout manager
     * @return a non-opaque panel
     */
    public static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    /**
     * @param t top
     * @param l left
     * @param b bottom
     * @param r right
     * @return an empty border
     */
    public static Border pad(int t, int l, int b, int r) {
        return BorderFactory.createEmptyBorder(t, l, b, r);
    }

    /**
     * Stacks components vertically at full width, pinned to the top.
     *
     * @param gap vertical gap in pixels
     * @param cs  components
     * @return the container
     */
    public static JPanel stack(int gap, Component... cs) {
        JPanel p = transparent(new java.awt.LayoutManager() {
            @Override
            public void addLayoutComponent(String name, Component comp) {
            }

            @Override
            public void removeLayoutComponent(Component comp) {
            }

            @Override
            public Dimension preferredLayoutSize(java.awt.Container parent) {
                int w = 0;
                int h = 0;
                int shown = 0;
                for (Component c : parent.getComponents()) {
                    if (!c.isVisible()) {
                        continue;
                    }
                    Dimension d = c.getPreferredSize();
                    w = Math.max(w, d.width);
                    h += d.height + (shown++ > 0 ? gap : 0);
                }
                Insets in = parent.getInsets();
                return new Dimension(w + in.left + in.right, h + in.top + in.bottom);
            }

            @Override
            public Dimension minimumLayoutSize(java.awt.Container parent) {
                return preferredLayoutSize(parent);
            }

            @Override
            public void layoutContainer(java.awt.Container parent) {
                Insets in = parent.getInsets();
                int y = in.top;
                int w = parent.getWidth() - in.left - in.right;
                for (Component c : parent.getComponents()) {
                    if (!c.isVisible()) {
                        continue;
                    }
                    int h = c.getPreferredSize().height;
                    c.setBounds(in.left, y, w, h);
                    y += h + gap;
                }
            }
        });
        for (Component c : cs) {
            p.add(c);
        }
        return p;
    }

    /**
     * Lays components out left to right, vertically centred.
     *
     * @param gap horizontal gap
     * @param cs  components
     * @return the container
     */
    public static JPanel row(int gap, Component... cs) {
        JPanel p = transparent(new FlowLayout(FlowLayout.LEFT, gap, 0));
        for (Component c : cs) {
            p.add(c);
        }
        return p;
    }

    /**
     * Lays components out in equal-width columns.
     *
     * @param cols number of columns
     * @param gap  gap between cells
     * @param cs   components
     * @return the container
     */
    public static JPanel grid(int cols, int gap, Component... cs) {
        JPanel p = transparent(new GridLayout(0, cols, gap, gap));
        for (Component c : cs) {
            p.add(c);
        }
        return p;
    }

    /**
     * Lays components out side by side using proportional widths and equal height.
     *
     * @param gap     gap between columns
     * @param weights relative width of each column
     * @param cs      components
     * @return the container
     */
    public static JPanel columns(int gap, double[] weights, JComponent... cs) {
        JPanel p = transparent(null);
        p.setLayout(new java.awt.LayoutManager() {
            @Override
            public void addLayoutComponent(String name, Component comp) {
            }

            @Override
            public void removeLayoutComponent(Component comp) {
            }

            @Override
            public Dimension preferredLayoutSize(java.awt.Container parent) {
                int w = gap * (cs.length - 1);
                int h = 0;
                for (JComponent c : cs) {
                    w += c.getPreferredSize().width;
                    h = Math.max(h, c.getPreferredSize().height);
                }
                return new Dimension(w, h);
            }

            @Override
            public Dimension minimumLayoutSize(java.awt.Container parent) {
                return new Dimension(0, preferredLayoutSize(parent).height);
            }

            @Override
            public void layoutContainer(java.awt.Container parent) {
                double sum = 0;
                for (double w : weights) {
                    sum += w;
                }
                int avail = parent.getWidth() - gap * (cs.length - 1);
                int x = 0;
                for (int i = 0; i < cs.length; i++) {
                    int w = i == cs.length - 1 ? parent.getWidth() - x : (int) Math.round(avail * weights[i] / sum);
                    cs[i].setBounds(x, 0, w, parent.getHeight());
                    x += w + gap;
                }
            }
        });
        for (JComponent c : cs) {
            p.add(c);
        }
        return p;
    }

    /**
     * Wraps a field with a caption above it.
     *
     * @param caption caption text
     * @param field   the input component
     * @return the combined panel
     */
    public static JPanel labelled(String caption, JComponent field) {
        JPanel p = transparent(new BorderLayout(0, 5));
        p.add(fieldLabel(caption), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    /**
     * @param w width
     * @param h height
     * @return an invisible fixed-size spacer
     */
    public static JComponent spacer(int w, int h) {
        JPanel p = transparent(null);
        p.setPreferredSize(new Dimension(w, h));
        return p;
    }
}
