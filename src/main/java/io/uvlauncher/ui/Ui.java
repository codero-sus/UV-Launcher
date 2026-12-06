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
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

/**
 * Shared Swing component builders for a consistent modern look across views.
 * Pure Java — every helper returns a styled, theme-aware component.
 */
public final class Ui {

    private Ui() {}

    /* ---------- colors ---------- */

    public static Color bg()      { return DarkTheme.color("UV.bg"); }
    public static Color bg1()     { return DarkTheme.color("UV.bg1"); }
    public static Color surface() { return DarkTheme.color("UV.surface"); }
    public static Color glass()   { return DarkTheme.color("UV.glass"); }
    public static Color glassHi() { return DarkTheme.color("UV.glassHi"); }
    public static Color border()  { return DarkTheme.color("UV.border"); }
    public static Color borderHi(){ return DarkTheme.color("UV.borderHi"); }
    public static Color text()    { return DarkTheme.color("UV.text"); }
    public static Color dim()     { return DarkTheme.color("UV.textDim"); }
    public static Color faint()   { return DarkTheme.color("UV.textFaint"); }
    public static Color brand()   { return DarkTheme.color("UV.brand"); }
    public static Color brandDark(){return DarkTheme.color("UV.brandDark"); }
    public static Color accent()  { return DarkTheme.color("UV.accent"); }
    public static Color green()   { return DarkTheme.color("UV.green"); }
    public static Color amber()   { return DarkTheme.color("UV.amber"); }
    public static Color red()     { return DarkTheme.color("UV.red"); }

    /** A fully transparent color (for opaque-false surfaces). */
    public static Color transparent() { return new Color(0, 0, 0, 0); }

    /* ---------- surfaces ---------- */

    /** A glassy card panel with padding and a subtle border. */
    public static JPanel card() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(glass());
        p.setBorder(new EmptyBorder(18, 18, 18, 18));
        return p;
    }

    /** A titled section label (uppercase, dim). */
    public static JLabel section(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setForeground(faint());
        l.setFont(l.getFont().deriveFont(Font.BOLD, 11f));
        return l;
    }

    /** A large page title. */
    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 22f));
        l.setForeground(text());
        return l;
    }

    public static JLabel subtitle(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(dim());
        l.setFont(l.getFont().deriveFont(12f));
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
        l.setFont(l.getFont().deriveFont(10f));
        return l;
    }

    /* ---------- buttons ---------- */

    /** A standard glass button with an icon + label. */
    public static JButton button(String label, Icon icon, ActionListener l) {
        JButton b = new JButton(label);
        b.setIcon(icon);
        b.setForeground(text());
        b.setBackground(glassHi());
        b.setBorder(new LineBorder(border(), 1, true));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(8, 14, 8, 14));
        b.addActionListener(l);
        return b;
    }

    public static JButton button(String label, ActionListener l) {
        return button(label, null, l);
    }

    /** A primary (brand gradient) button. */
    public static JButton primary(String label, Icon icon, ActionListener l) {
        JButton b = new JButton(label);
        b.setIcon(icon);
        b.setForeground(Color.WHITE);
        b.setBackground(brandDark());
        b.setBorder(new LineBorder(brand(), 1, true));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(8, 16, 8, 16));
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
        b.setBorder(new LineBorder(border(), 1, true));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(6, 8, 6, 8));
        b.addActionListener(l);
        return b;
    }

    /** A danger (red-tinted) icon button. */
    public static JButton dangerButton(Icon icon, String tooltip, ActionListener l) {
        JButton b = iconButton(icon, tooltip, l);
        b.setForeground(red());
        b.setBorder(new LineBorder(new Color(0x7F, 0x1D, 0x1D), 1, true));
        return b;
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
        p.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                l.actionPerformed(new ActionEvent(p, ActionEvent.ACTION_PERFORMED, "click"));
            }
        });
        return p;
    }
}
