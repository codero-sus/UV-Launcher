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
 * <p>This gives UV-Launcher the clean, modern dark look of TLauncher / TL
 * Legacy: deep navy background, glassy surfaces, brand-blue accents, and
 * readable light text throughout every Swing component.
 */
public final class DarkTheme {

    private DarkTheme() {}

    public static void install() {
        // Palette
        Color bg        = new Color(0x0A, 0x0E, 0x1A);
        Color bg1       = new Color(0x0F, 0x14, 0x24);
        Color surface   = new Color(0x16, 0x1C, 0x30);
        Color glass     = new Color(0x1B, 0x23, 0x3A);
        Color glassHi   = new Color(0x23, 0x2C, 0x48);
        Color border    = new Color(0x2A, 0x33, 0x50);
        Color borderHi  = new Color(0x3A, 0x46, 0x6E);
        Color text      = new Color(0xE8, 0xEC, 0xF5);
        Color textDim   = new Color(0x9A, 0xA4, 0xBD);
        Color textFaint = new Color(0x6B, 0x75, 0x92);
        Color brand     = new Color(0x3B, 0x82, 0xF6);
        Color brandDark = new Color(0x25, 0x63, 0xEB);
        Color accent    = new Color(0x06, 0xB6, 0xD4);
        Color green     = new Color(0x22, 0xC5, 0x5E);
        Color amber     = new Color(0xF5, 0x9E, 0x0B);
        Color red       = new Color(0xEF, 0x44, 0x44);

        UIManager.put("Panel.background", bg1);
        UIManager.put("Panel.foreground", text);
        UIManager.put("Panel.opaque", Boolean.TRUE);

        UIManager.put("Control.background", glass);
        UIManager.put("Control.foreground", text);
        UIManager.put("Control.shadow", new Color(0x05, 0x08, 0x10));
        UIManager.put("Control.light", glassHi);
        UIManager.put("Control.highlight", glassHi);
        UIManager.put("Control.darkShadow", border);
        UIManager.put("Control.shadow", new Color(0x05, 0x08, 0x10));

        UIManager.put("Button.background", glass);
        UIManager.put("Button.foreground", text);
        UIManager.put("Button.borderPaint", border);
        UIManager.put("Button.focus", brand);
        UIManager.put("Button.focusPainted", Boolean.TRUE);
        UIManager.put("Button.textShiftOffset", 0);

        UIManager.put("ToggleButton.background", glass);
        UIManager.put("ToggleButton.foreground", textDim);
        UIManager.put("ToggleButton.borderPaint", border);

        UIManager.put("Label.foreground", text);
        UIManager.put("Label.disabledForeground", textFaint);

        UIManager.put("TextField.background", new Color(0x0C, 0x11, 0x20));
        UIManager.put("TextField.foreground", text);
        UIManager.put("TextField.caretColor", brand);
        UIManager.put("TextField.selectionBackground", new Color(0x1E, 0x40, 0x80));
        UIManager.put("TextField.selectionForeground", text);
        UIManager.put("TextField.border", new javax.swing.plaf.BorderUIResource(
                new javax.swing.border.LineBorder(border, 1, true)));

        UIManager.put("TextArea.background", new Color(0x0C, 0x11, 0x20));
        UIManager.put("TextArea.foreground", text);
        UIManager.put("TextArea.caretColor", brand);
        UIManager.put("TextArea.selectionBackground", new Color(0x1E, 0x40, 0x80));

        UIManager.put("ComboBox.background", glass);
        UIManager.put("ComboBox.foreground", text);
        UIManager.put("ComboBox.border", new javax.swing.plaf.BorderUIResource(
                new javax.swing.border.LineBorder(border, 1, true)));
        UIManager.put("ComboBox.selectionBackground", brandDark);

        UIManager.put("ScrollBar.background", surface);
        UIManager.put("ScrollBar.foreground", textFaint);
        UIManager.put("ScrollBar.thumb", glassHi);
        UIManager.put("ScrollBar.thumbHighlight", brand);
        UIManager.put("ScrollBar.thumbShadow", border);
        UIManager.put("ScrollBar.track", surface);

        UIManager.put("List.background", bg1);
        UIManager.put("List.foreground", text);
        UIManager.put("List.selectionBackground", brandDark);
        UIManager.put("List.selectionForeground", text);

        UIManager.put("Menu.background", glass);
        UIManager.put("Menu.foreground", text);
        UIManager.put("Menu.selectionBackground", brandDark);
        UIManager.put("Menu.selectionForeground", text);
        UIManager.put("Menu.border", new javax.swing.plaf.BorderUIResource(
                new javax.swing.border.LineBorder(border, 1, true)));
        UIManager.put("MenuItem.background", glass);
        UIManager.put("MenuItem.foreground", text);
        UIManager.put("MenuItem.selectionBackground", brandDark);
        UIManager.put("MenuItem.selectionForeground", text);

        UIManager.put("TitledBorder.titleColor", textDim);
        UIManager.put("TitledBorder.border", new javax.swing.plaf.BorderUIResource(
                new javax.swing.border.LineBorder(border, 1, true)));
        UIManager.put("ToolTip.background", surface);
        UIManager.put("ToolTip.foreground", text);
        UIManager.put("ToolTip.border", new javax.swing.plaf.BorderUIResource(
                new javax.swing.border.LineBorder(borderHi, 1, true)));

        UIManager.put("OptionPane.background", bg1);
        UIManager.put("OptionPane.foreground", text);
        UIManager.put("OptionPane.border", new javax.swing.plaf.BorderUIResource(
                new javax.swing.border.LineBorder(border, 1, true)));

        UIManager.put("ProgressBar.background", surface);
        UIManager.put("ProgressBar.foreground", brand);
        UIManager.put("ProgressBar.selectionBackground", accent);

        // Status colors reused by custom components.
        UIManager.put("UV.bg", bg);
        UIManager.put("UV.bg1", bg1);
        UIManager.put("UV.surface", surface);
        UIManager.put("UV.glass", glass);
        UIManager.put("UV.glassHi", glassHi);
        UIManager.put("UV.border", border);
        UIManager.put("UV.borderHi", borderHi);
        UIManager.put("UV.text", text);
        UIManager.put("UV.textDim", textDim);
        UIManager.put("UV.textFaint", textFaint);
        UIManager.put("UV.brand", brand);
        UIManager.put("UV.brandDark", brandDark);
        UIManager.put("UV.accent", accent);
        UIManager.put("UV.green", green);
        UIManager.put("UV.amber", amber);
        UIManager.put("UV.red", red);
    }

    /** Convenience: read a theme color by key. */
    public static Color color(String key) {
        Object v = UIManager.get(key);
        return v instanceof Color c ? c : new Color(0xE8, 0xEC, 0xF5);
    }
}
