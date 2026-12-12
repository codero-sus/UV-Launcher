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
 * Installs a modern dark theme for Swing by overriding the default
 * {@link UIManager} color/font defaults. Pure JDK — no external L&F needed.
 *
 * <p>This gives UV-Launcher a refined, modern dark look: deep navy background,
 * layered glass surfaces, brand-blue accents, rounded controls and readable
 * light text throughout every Swing component.
 */
public final class DarkTheme {

    private DarkTheme() {}

    public static void install() {
        // ---- Palette (cohesive, layered dark) ----
        Color bg         = new Color(0x0B, 0x10, 0x1C);
        Color bg1        = new Color(0x11, 0x17, 0x28);
        Color surface    = new Color(0x16, 0x1E, 0x32);
        Color glass      = new Color(0x1B, 0x24, 0x3B);
        Color glassHi    = new Color(0x24, 0x2E, 0x4A);
        Color glassHi2   = new Color(0x2D, 0x39, 0x56);
        Color border     = new Color(0x2A, 0x35, 0x52);
        Color borderHi   = new Color(0x3D, 0x4B, 0x73);
        Color text       = new Color(0xEC, 0xF0, 0xF8);
        Color textDim    = new Color(0xA4, 0xAF, 0xC6);
        Color textFaint  = new Color(0x6E, 0x78, 0x93);
        Color brand      = new Color(0x4C, 0x9A, 0xFF);
        Color brandDark  = new Color(0x2F, 0x6F, 0xE6);
        Color brandSoft  = new Color(0x1E, 0x3A, 0x6B);
        Color accent     = new Color(0x22, 0xD3, 0xEE);
        Color purple     = new Color(0xA7, 0x8B, 0xFA);
        Color green      = new Color(0x34, 0xD3, 0x99);
        Color amber      = new Color(0xFB, 0xBF, 0x24);
        Color red        = new Color(0xF8, 0x71, 0x76);

        // ---- Fonts: use a clean system UI font stack ----
        Font uiFont = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        Font uiFontBold = uiFont.deriveFont(Font.BOLD);
        UIManager.put("defaultFont", uiFont);
        UIManager.put("Label.font", uiFont);
        UIManager.put("Button.font", uiFont);
        UIManager.put("ToggleButton.font", uiFont);
        UIManager.put("TextField.font", uiFont);
        UIManager.put("TextArea.font", uiFont);
        UIManager.put("ComboBox.font", uiFont);
        UIManager.put("List.font", uiFont);
        UIManager.put("Menu.font", uiFont);
        UIManager.put("MenuItem.font", uiFont);
        UIManager.put("ToolTip.font", uiFont);
        UIManager.put("OptionPane.font", uiFont);
        UIManager.put("TitledBorder.font", uiFontBold);

        // ---- Backgrounds / panels ----
        UIManager.put("Panel.background", bg1);
        UIManager.put("Panel.foreground", text);
        UIManager.put("Panel.opaque", Boolean.TRUE);

        // ---- Controls ----
        UIManager.put("Control.background", glass);
        UIManager.put("Control.foreground", text);
        UIManager.put("Control.shadow", new Color(0x05, 0x08, 0x10));
        UIManager.put("Control.light", glassHi);
        UIManager.put("Control.highlight", glassHi);
        UIManager.put("Control.darkShadow", border);

        // ---- Buttons ----
        UIManager.put("Button.background", glass);
        UIManager.put("Button.foreground", text);
        UIManager.put("Button.borderPaint", border);
        UIManager.put("Button.focus", brand);
        UIManager.put("Button.focusPainted", Boolean.FALSE);
        UIManager.put("Button.textShiftOffset", 0);
        UIManager.put("Button.margin", new Insets(6, 14, 6, 14));

        UIManager.put("ToggleButton.background", glass);
        UIManager.put("ToggleButton.foreground", textDim);
        UIManager.put("ToggleButton.borderPaint", border);

        // ---- Labels ----
        UIManager.put("Label.foreground", text);
        UIManager.put("Label.disabledForeground", textFaint);

        // ---- Text fields ----
        UIManager.put("TextField.background", new Color(0x0D, 0x13, 0x22));
        UIManager.put("TextField.foreground", text);
        UIManager.put("TextField.caretColor", brand);
        UIManager.put("TextField.selectionBackground", new Color(0x1E, 0x40, 0x80));
        UIManager.put("TextField.selectionForeground", text);
        UIManager.put("TextField.border", new javax.swing.plaf.BorderUIResource(
                new RoundedBorder(8, border, false)));

        // ---- Text areas ----
        UIManager.put("TextArea.background", new Color(0x0D, 0x13, 0x22));
        UIManager.put("TextArea.foreground", text);
        UIManager.put("TextArea.caretColor", brand);
        UIManager.put("TextArea.selectionBackground", new Color(0x1E, 0x40, 0x80));

        // ---- Combo boxes ----
        UIManager.put("ComboBox.background", glass);
        UIManager.put("ComboBox.foreground", text);
        UIManager.put("ComboBox.border", new javax.swing.plaf.BorderUIResource(
                new RoundedBorder(8, border, false)));
        UIManager.put("ComboBox.selectionBackground", brandDark);
        UIManager.put("ComboBox.arrowButton", "ComboBox.arrowButtonBackground");

        // ---- Scroll bars ----
        UIManager.put("ScrollBar.background", surface);
        UIManager.put("ScrollBar.foreground", textFaint);
        UIManager.put("ScrollBar.thumb", glassHi2);
        UIManager.put("ScrollBar.thumbHighlight", brand);
        UIManager.put("ScrollBar.thumbShadow", border);
        UIManager.put("ScrollBar.track", surface);
        UIManager.put("ScrollBar.width", 12);

        // ---- Lists ----
        UIManager.put("List.background", bg1);
        UIManager.put("List.foreground", text);
        UIManager.put("List.selectionBackground", brandSoft);
        UIManager.put("List.selectionForeground", text);

        // ---- Menus ----
        UIManager.put("Menu.background", glass);
        UIManager.put("Menu.foreground", text);
        UIManager.put("Menu.selectionBackground", brandSoft);
        UIManager.put("Menu.selectionForeground", text);
        UIManager.put("Menu.border", new javax.swing.plaf.BorderUIResource(
                new RoundedBorder(8, border, false)));
        UIManager.put("MenuItem.background", glass);
        UIManager.put("MenuItem.foreground", text);
        UIManager.put("MenuItem.selectionBackground", brandSoft);
        UIManager.put("MenuItem.selectionForeground", text);

        // ---- Misc ----
        UIManager.put("TitledBorder.titleColor", textDim);
        UIManager.put("TitledBorder.border", new javax.swing.plaf.BorderUIResource(
                new RoundedBorder(8, border, false)));
        UIManager.put("ToolTip.background", surface);
        UIManager.put("ToolTip.foreground", text);
        UIManager.put("ToolTip.border", new javax.swing.plaf.BorderUIResource(
                new RoundedBorder(8, borderHi, false)));

        UIManager.put("OptionPane.background", bg1);
        UIManager.put("OptionPane.foreground", text);
        UIManager.put("OptionPane.border", new javax.swing.plaf.BorderUIResource(
                new RoundedBorder(12, border, false)));

        UIManager.put("ProgressBar.background", surface);
        UIManager.put("ProgressBar.foreground", brand);
        UIManager.put("ProgressBar.selectionBackground", accent);

        // ---- Exposed palette for custom components ----
        UIManager.put("UV.bg", bg);
        UIManager.put("UV.bg1", bg1);
        UIManager.put("UV.surface", surface);
        UIManager.put("UV.glass", glass);
        UIManager.put("UV.glassHi", glassHi);
        UIManager.put("UV.glassHi2", glassHi2);
        UIManager.put("UV.border", border);
        UIManager.put("UV.borderHi", borderHi);
        UIManager.put("UV.text", text);
        UIManager.put("UV.textDim", textDim);
        UIManager.put("UV.textFaint", textFaint);
        UIManager.put("UV.brand", brand);
        UIManager.put("UV.brandDark", brandDark);
        UIManager.put("UV.brandSoft", brandSoft);
        UIManager.put("UV.accent", accent);
        UIManager.put("UV.purple", purple);
        UIManager.put("UV.green", green);
        UIManager.put("UV.amber", amber);
        UIManager.put("UV.red", red);
    }

    /** Convenience: read a theme color by key. */
    public static Color color(String key) {
        Object v = UIManager.get(key);
        return v instanceof Color c ? c : new Color(0xEC, 0xF0, 0xF8);
    }

    /**
     * A rounded border used for inputs, cards and controls. Pure Swing
     * {@link javax.swing.border.Border} — no external deps.
     */
    public static final class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final int radius;
        private final Color color;
        private final boolean focus;

        public RoundedBorder(int radius, Color color) {
            this(radius, color, false);
        }

        public RoundedBorder(int radius, Color color, boolean focus) {
            this.radius = radius;
            this.color = color;
            this.focus = focus;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(focus ? 1.6f : 1.0f));
            int r = Math.min(radius, Math.min(w, h) / 2);
            g2.drawRoundRect(x + 0.5, y + 0.5, w - 1, h - 1, r, r);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }
    }
}
