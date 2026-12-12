/*
 * UV-Launcher - The Next Gen Minecraft Launcher.
 * Copyright (C) 2026 codero-sus <uusseerr0hero@gmail.com>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package io.uvlauncher.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * Shared Swing component builders for a consistent modern look across views.
 * Pure Java — every helper returns a styled, theme-aware component with
 * rounded borders and subtle hover affordances.
 */
public final class Ui {

    private Ui() {}

    /* ---------- colors ---------- */

    public static Color bg()       { return DarkTheme.color("UV.bg"); }
    public static Color bg1()      { return DarkTheme.color("UV.bg1"); }
    public static Color surface()  { return DarkTheme.color("UV.surface"); }
    public static Color glass()    { return DarkTheme.color("UV.glass"); }
    public static Color glassHi()  { return DarkTheme.color("UV.glassHi"); }
    public static Color glassHi2() { return DarkTheme.color("UV.glassHi2"); }
    public static Color border()   { return DarkTheme.color("UV.border"); }
    public static Color borderHi() { return DarkTheme.color("UV.borderHi"); }
    public static Color text()     { return DarkTheme.color("UV.text"); }
    public static Color dim()      { return DarkTheme.color("UV.textDim"); }
    public static Color faint()    { return DarkTheme.color("UV.textFaint"); }
    public static Color brand()    { return DarkTheme.color("UV.brand"); }
    public static Color brandDark(){ return DarkTheme.color("UV.brandDark"); }
    public static Color brandSoft(){ return DarkTheme.color("UV.brandSoft"); }
    public static Color accent()   { return DarkTheme.color("UV.accent"); }
    public static Color purple()   { return DarkTheme.color("UV.purple"); }
    public static Color green()    { return DarkTheme.color("UV.green"); }
    public static Color amber()    { return DarkTheme.color("UV.amber"); }
    public static Color red()      { return DarkTheme.color("UV.red"); }

    /** A fully transparent color (for opaque-false surfaces). */
    public static Color transparent() { return new Color(0, 0, 0, 0); }

    /* ---------- borders ---------- */

    public static DarkTheme.RoundedBorder rb(int r) { return new DarkTheme.RoundedBorder(r, border()); }
    public static DarkTheme.RoundedBorder rb(int r, Color c) { return new DarkTheme.RoundedBorder(r, c); }

    /* ---------- surfaces ---------- */

    /** A glassy card panel with rounded corners, padding and a subtle border. */
    public static JPanel card() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(glass());
        p.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                rb(12, border()), new EmptyBorder(18, 18, 18, 18)));
        return p;
    }

    /** A flat card with rounded corners — lighter than {@link #card()}. */
    public static JPanel flatCard() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(surface());
        p.setBorder(rb(10));
        return p;
    }

    /** A hover-aware card that lifts on mouse-over. */
    public static JPanel hoverCard() {
        JPanel p = flatCard();
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.addMouseListener(hoverLift());
        return p;
    }

    private static MouseAdapter hoverLift() {
        return new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { setBg((JComponent) e.getComponent(), glassHi()); }
            @Override public void mouseExited(MouseEvent e) { setBg((JComponent) e.getComponent(), surface()); }
        };
    }

    private static void setBg(JComponent c, Color color) {
        c.setBackground(color);
        c.repaint();
    }

    /* ---------- labels ---------- */

    /** A titled section label (uppercase, dim, tracked). */
    public static JLabel section(String text) {
        JLabel l = new JLabel("  " + text.toUpperCase());
        l.setForeground(faint());
        l.setFont(l.getFont().deriveFont(Font.BOLD, 10.5f));
        return l;
    }

    /** A large page title. */
    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 19f));
        l.setForeground(text());
        return l;
    }

    public static JLabel subtitle(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(dim());
        l.setFont(l.getFont().deriveFont(12.5f));
        return l;
    }

    public static JLabel body(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(dim());
        return l;
    }

    public static JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(faint());
        l.setFont(l.getFont().deriveFont(10.5f));
        return l;
    }

    /** A label with a leading icon. */
    public static JLabel withIcon(String text, String iconName, Color iconColor, int size) {
        JLabel l = new JLabel("  " + text);
        l.setIcon(Icons.icon(iconName, iconColor, size));
        return l;
    }

    /* ---------- buttons ---------- */

    /** A standard glass button with rounded corners and hover lift. */
    public static JButton button(String label, Icon icon, ActionListener l) {
        JButton b = new JButton(label);
        b.setIcon(icon);
        b.setForeground(text());
        b.setBackground(glass());
        b.setBorder(rb(8, border()));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(7, 14, 7, 14));
        addHover(b, glass(), glassHi2());
        b.addActionListener(l);
        return b;
    }

    public static JButton button(String label, ActionListener l) {
        return button(label, null, l);
    }

    /** A primary (brand) button with rounded corners and a glow on hover. */
    public static JButton primary(String label, Icon icon, ActionListener l) {
        JButton b = new JButton(label);
        b.setIcon(icon);
        b.setForeground(Color.WHITE);
        b.setBackground(brandDark());
        b.setBorder(rb(8, brandDark()));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(8, 18, 8, 18));
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        addHover(b, brandDark(), brand());
        b.addActionListener(l);
        return b;
    }

    public static JButton primary(String label, ActionListener l) {
        return primary(label, null, l);
    }

    /** A small icon-only button (ghost). */
    public static JButton iconButton(Icon icon, String tooltip, ActionListener l) {
        JButton b = new JButton(icon);
        b.setToolTipText(tooltip);
        b.setForeground(dim());
        b.setBackground(glass());
        b.setBorder(rb(8, border()));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(6, 8, 6, 8));
        addHover(b, glass(), glassHi2());
        b.addActionListener(l);
        return b;
    }

    /** A danger (red-tinted) icon button. */
    public static JButton dangerButton(Icon icon, String tooltip, ActionListener l) {
        JButton b = iconButton(icon, tooltip, l);
        b.setForeground(red());
        b.setBorder(rb(8, new Color(0x7F, 0x1D, 0x1D)));
        b.setBackground(new Color(0x2A, 0x14, 0x16));
        return b;
    }

    /** Add mouse-over lift behavior to a button. */
    private static void addHover(JButton b, Color normal, Color hover) {
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(hover); b.repaint(); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(normal); b.repaint(); }
        });
    }

    /* ---------- fields ---------- */

    public static JTextField field(String placeholder) {
        JTextField f = new JTextField();
        f.setPlaceholderText(placeholder);
        f.setForeground(text());
        f.setCaretColor(brand());
        return f;
    }

    public static JTextArea textarea(int rows) {
        JTextArea t = new JTextArea(rows, 30);
        t.setForeground(text());
        t.setCaretColor(brand());
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        return t;
    }

    public static JComboBox<String> select(String[] items) {
        JComboBox<String> s = new JComboBox<>(items);
        s.setForeground(text());
        return s;
    }

    /* ---------- layout helpers ---------- */

    /** A vertical flow panel with gap. */
    public static JPanel col(int gap) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (gap > 0) p.add(Box.createVerticalStrut(gap));
        return p;
    }

    public static JPanel row(int gap) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        return p;
    }

    public static JPanel row(FlowLayout fl, int gap) {
        JPanel p = new JPanel(fl);
        p.setOpaque(false);
        return p;
    }

    public static JPanel centered(Component c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    /** Add a component with left alignment to a BoxLayout panel. */
    public static void add(JPanel p, Component c, int topGap) {
        if (topGap > 0) p.add(Box.createVerticalStrut(topGap));
        p.add(c);
    }

    /** A horizontal strut. */
    public static JComponent strut(int w, int h) {
        return new Box.Filler(new Dimension(w, h), new Dimension(w, h), new Dimension(w, h));
    }

    public static JLabel iconLabel(Icon icon, int size) {
        JLabel l = new JLabel(icon);
        l.setPreferredSize(new Dimension(size, size));
        return l;
    }

    /** Wrap a consumer into an ActionListener (for lambdas). */
    public static ActionListener of(Consumer<ActionEvent> c) {
        return e -> c.accept(e);
    }

    /** Make a JPanel respond to clicks (JPanel has no addActionListener). */
    public static JPanel clickable(JPanel p, ActionListener l) {
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                l.actionPerformed(new ActionEvent(p, ActionEvent.ACTION_PERFORMED, "click"));
            }
        });
        return p;
    }

    /* ---------- composite components ---------- */

    /**
     * A stat card: large value + label, optional accent color and icon.
     * Used by the home/dashboard views.
     */
    public static JPanel stat(String value, String label, String iconName, Color accent) {
        JPanel p = flatCard();
        p.setLayout(new BorderLayout(8, 4));
        p.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                p.getBorder(), new EmptyBorder(16, 16, 16, 16)));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        if (iconName != null) top.add(Icons.icon(iconName, accent, 18));

        JLabel v = new JLabel(value);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 26f));
        v.setForeground(accent);
        top.add(v);
        p.add(top, BorderLayout.NORTH);

        JLabel l = new JLabel(label);
        l.setForeground(dim());
        p.add(l, BorderLayout.SOUTH);
        return p;
    }

    /**
     * A segmented control: a row of mutually-exclusive options with a sliding
     * active highlight. Returns the panel plus a way to set the active index.
     */
    public static Segmented segmented(String[] options) {
        return new Segmented(options);
    }

    /** A modern segmented control with a glassy track and active pill. */
    public static final class Segmented {
        private final String[] options;
        private int active = 0;
        private final JPanel panel;

        Segmented(String[] options) {
            this.options = options;
            panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            panel.setOpaque(false);
            panel.setBorder(rb(8, border()));
            panel.setBackground(bg1());
            panel.setPreferredSize(new Dimension(0, 34));
            repaint();
        }

        public JPanel panel() { return panel; }

        public void setActive(int index) {
            if (index < 0 || index >= options.length) return;
            active = index;
            repaint();
        }

        public int active() { return active; }

        public String selected() { return options[active]; }

        public void onChange(Runnable r) { this.onChange = r; }

        private Runnable onChange = () -> {};

        private void repaint() {
            panel.removeAll();
            for (int i = 0; i < options.length; i++) {
                JButton b = new JButton(options[i]);
                boolean on = i == active;
                b.setForeground(on ? Color.WHITE : dim());
                b.setBackground(on ? brandDark() : transparent());
                b.setBorder(rb(6, transparent()));
                b.setFocusPainted(false);
                b.setContentAreaFilled(false);
                b.setOpaque(true);
                b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                b.setMargin(new Insets(5, 14, 5, 14));
                b.setFont(b.getFont().deriveFont(on ? Font.BOLD : Font.PLAIN, 12f));
                final int idx = i;
                b.addActionListener(e -> {
                    if (active != idx) {
                        active = idx;
                        repaint();
                        onChange.run();
                    }
                });
                panel.add(b);
            }
            panel.revalidate();
            panel.repaint();
        }
    }
}
