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
import java.awt.*;

/**
 * Modern, pure-Java icons drawn with {@link Graphics2D} — no SVG, no image
 * files. Feather/Lucide-style line icons that scale crisply and recolor via
 * the theme accent, matching the clean modern look of TLauncher / TL Legacy.
 *
 * <p>Each icon is a lightweight {@link Icon} that paints a 24×24 glyph. Use
 * {@link #icon(String, Color, int)} to get an icon at a given size and color.
 */
public final class Icons {

    private Icons() {}

    /** Create an icon for the named glyph, painted at {@code size} px. */
    public static Icon icon(String name, Color color, int size) {
        return new DrawnIcon(name, color, size);
    }

    /** Create an icon with the theme brand color at a default 18px size. */
    public static Icon icon(String name) {
        return new DrawnIcon(name, DarkTheme.color("UV.textDim"), 18);
    }

    private static final class DrawnIcon implements Icon {
        private final String name;
        private final Color color;
        private final int size;

        DrawnIcon(String name, Color color, int size) {
            this.name = name;
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(x, y);
            double scale = size / 24.0;
            g2.scale(scale, scale);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            paint(g2, name);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }

    private static void paint(Graphics2D g, String name) {
        switch (name) {
            case "home" -> {
                g.drawLine(3, 12, 12, 3);
                g.drawLine(12, 3, 21, 12);
                g.drawLine(3, 12, 3, 21);
                g.drawLine(3, 21, 21, 21);
                g.drawLine(21, 21, 21, 12);
                g.drawLine(10, 21, 10, 16);
                g.drawLine(14, 16, 14, 21);
                g.drawLine(10, 16, 14, 16);
            }
            case "block" -> {
                g.drawLine(12, 2, 22, 7);
                g.drawLine(22, 7, 22, 17);
                g.drawLine(22, 17, 12, 22);
                g.drawLine(12, 22, 2, 17);
                g.drawLine(2, 17, 2, 7);
                g.drawLine(2, 7, 12, 2);
                g.drawLine(12, 2, 12, 12);
                g.drawLine(12, 12, 12, 22);
                g.drawLine(2, 7, 12, 12);
                g.drawLine(12, 12, 22, 7);
            }
            case "user" -> {
                g.drawOval(8, 3, 8, 8);
                g.drawArc(4, 14, 20, 14, 180, 180);
            }
            case "download" -> {
                g.drawLine(12, 3, 12, 14);
                g.drawLine(8, 10, 12, 14);
                g.drawLine(16, 10, 12, 14);
                g.drawLine(5, 18, 5, 20);
                g.drawLine(19, 18, 19, 20);
                g.drawLine(5, 20, 19, 20);
            }
            case "box" -> {
                g.drawLine(3, 7, 12, 3);
                g.drawLine(12, 3, 21, 7);
                g.drawLine(21, 7, 21, 17);
                g.drawLine(21, 17, 12, 21);
                g.drawLine(12, 21, 3, 17);
                g.drawLine(3, 17, 3, 7);
                g.drawLine(3, 7, 12, 12);
                g.drawLine(12, 12, 21, 7);
                g.drawLine(12, 3, 12, 21);
            }
            case "logs" -> {
                g.drawRect(3, 5, 18, 14);
                g.drawLine(7, 9, 12, 9);
                g.drawLine(7, 13, 10, 13);
                g.drawLine(14, 13, 16, 13);
            }
            case "settings" -> {
                g.drawLine(4, 7, 20, 7);
                g.drawLine(4, 12, 20, 12);
                g.drawLine(4, 17, 20, 17);
                g.fillOval(6, 4, 7, 7);
                g.fillOval(13, 9, 7, 7);
                g.fillOval(7, 14, 7, 7);
            }
            case "bolt" -> {
                g.fillPolygon(new int[]{13, 6, 11, 9, 18, 13, 15},
                              new int[]{2, 13, 13, 22, 9, 9, 2}, 7);
            }
            case "play" -> {
                g.fillPolygon(new int[]{9, 19, 9}, new int[]{5, 12, 19}, 3);
            }
            case "plus" -> {
                g.drawLine(12, 5, 12, 19);
                g.drawLine(5, 12, 19, 12);
            }
            case "trash" -> {
                g.drawLine(9, 5, 15, 5);
                g.drawLine(10, 5, 10, 7);
                g.drawLine(14, 5, 14, 7);
                g.drawLine(7, 7, 17, 7);
                g.drawLine(8, 7, 8, 19);
                g.drawLine(16, 7, 16, 19);
                g.drawLine(7, 19, 17, 19);
            }
            case "copy" -> {
                g.drawRect(9, 9, 12, 12);
                g.drawRect(5, 5, 12, 12);
            }
            case "refresh" -> {
                g.drawArc(3, 4, 18, 18, 40, 300);
                g.fillPolygon(new int[]{21, 16, 17}, new int[]{6, 8, 11}, 3);
            }
            case "search" -> {
                g.drawOval(6, 6, 10, 10);
                g.drawLine(14, 14, 20, 20);
            }
            case "close" -> {
                g.drawLine(6, 6, 18, 18);
                g.drawLine(18, 6, 6, 18);
            }
            case "edit" -> {
                g.drawLine(5, 19, 16, 8);
                g.drawLine(16, 8, 19, 11);
                g.drawLine(19, 11, 13, 17);
                g.drawLine(13, 17, 5, 19);
                g.drawLine(4, 20, 8, 19);
                g.drawLine(4, 17, 7, 17);
            }
            case "folder" -> {
                g.drawPolyline(new int[]{3, 12, 21, 21, 3},
                               new int[]{7, 3, 7, 18, 18}, 5);
            }
            case "server" -> {
                g.drawRect(4, 4, 16, 7);
                g.drawRect(4, 13, 16, 7);
                g.fillOval(6, 7, 2, 2);
                g.fillOval(6, 16, 2, 2);
            }
            case "world" -> {
                g.drawOval(3, 3, 18, 18);
                g.drawLine(12, 3, 12, 21);
                g.drawOval(6, 9, 12, 6);
            }
            case "check" -> {
                g.drawLine(5, 12, 10, 17);
                g.drawLine(10, 17, 19, 7);
            }
            case "info" -> {
                g.drawCircle(12, 12, 9);
                g.drawLine(12, 10, 12, 16);
                g.fillOval(10, 7, 4, 4);
            }
            case "warning" -> {
                g.drawPolygon(new int[]{12, 4, 20}, new int[]{4, 20, 20}, 3);
                g.drawLine(12, 10, 12, 15);
                g.fillOval(10, 17, 4, 4);
            }
            case "gear" -> {
                g.drawOval(12, 12, 6, 6);
                for (int i = 0; i < 8; i++) {
                    double a = Math.toRadians(i * 45);
                    int cx = 12, cy = 12, r1 = 9, r2 = 11;
                    g.drawLine((int) (cx + Math.cos(a) * r1), (int) (cy + Math.sin(a) * r1),
                               (int) (cx + Math.cos(a) * r2), (int) (cy + Math.sin(a) * r2));
                }
            }
            case "shield" -> {
                g.drawLine(12, 3, 20, 6);
                g.drawLine(12, 3, 4, 6);
                g.drawLine(4, 6, 4, 13);
                g.drawLine(20, 6, 20, 13);
                g.drawLine(4, 13, 12, 21);
                g.drawLine(20, 13, 12, 21);
                g.drawLine(8, 13, 8, 16);
                g.drawLine(12, 11, 16, 16);
                g.drawLine(16, 13, 16, 16);
            }
            case "image" -> {
                g.drawRoundRect(3, 6, 18, 12, 2, 2);
                g.fillOval(7, 9, 4, 4);
                g.drawLine(13, 18, 18, 13);
                g.drawLine(14, 18, 19, 13);
                g.drawLine(15, 18, 20, 13);
            }
            case "cube" -> {
                g.drawLine(12, 2, 21, 7);
                g.drawLine(12, 2, 3, 7);
                g.drawLine(3, 7, 12, 12);
                g.drawLine(21, 7, 12, 12);
                g.drawLine(3, 7, 3, 17);
                g.drawLine(21, 7, 21, 17);
                g.drawLine(3, 17, 12, 22);
                g.drawLine(21, 17, 12, 22);
                g.drawLine(12, 12, 12, 22);
            }
            case "chip" -> {
                g.drawRoundRect(6, 6, 12, 12, 2, 2);
                g.drawLine(9, 6, 9, 3);
                g.drawLine(15, 6, 15, 3);
                g.drawLine(9, 18, 9, 21);
                g.drawLine(15, 18, 15, 21);
                g.drawLine(6, 9, 3, 9);
                g.drawLine(6, 15, 3, 15);
                g.drawLine(18, 9, 21, 9);
                g.drawLine(18, 15, 21, 15);
            }
            case "arrow-right" -> {
                g.drawLine(4, 12, 17, 12);
                g.drawLine(11, 7, 17, 12);
                g.drawLine(11, 17, 17, 12);
            }
            case "arrow-down" -> {
                g.drawLine(12, 4, 12, 17);
                g.drawLine(7, 12, 12, 17);
                g.drawLine(17, 12, 12, 17);
            }
            case "save" -> {
                g.drawLine(4, 5, 4, 19);
                g.drawLine(4, 5, 17, 5);
                g.drawLine(7, 5, 7, 3);
                g.drawLine(17, 5, 17, 19);
                g.drawLine(12, 19, 12, 10);
                g.drawLine(9, 19, 9, 10);
                g.drawLine(15, 19, 15, 10);
                g.drawLine(9, 10, 15, 10);
            }
            case "database" -> {
                g.drawArc(12, 5, 12, 8, 0, 360);
                g.drawArc(12, 13, 12, 8, 0, 360);
                g.drawLine(6, 9, 18, 9);
                g.drawLine(6, 17, 18, 17);
            }
            case "terminal" -> {
                g.drawRoundRect(3, 5, 18, 14, 2, 2);
                g.drawLine(7, 10, 11, 10);
                g.drawLine(11, 10, 8, 13);
                g.drawLine(13, 14, 17, 14);
            }
            default -> { }
        }
    }
}
