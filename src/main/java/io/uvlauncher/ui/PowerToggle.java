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
import java.awt.event.ActionEvent;

/**
 * The "⚡ I'm a Power User" toggle, rendered as a custom-painted switch pill.
 * Pure Java painting — no images or CSS.
 */
public class PowerToggle extends JToggleButton {

    private final int W = 200;
    private final int H = 38;

    public PowerToggle() {
        super("I'm a Power User");
        setPreferredSize(new Dimension(W, H));
        setFont(getFont().deriveFont(Font.BOLD, 12f));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new javax.swing.border.EmptyBorder(0, 0, 0, 0));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        boolean on = isSelected();
        Color bg = on ? Ui.brandDark() : Ui.glassHi();
        Color border = on ? Ui.brand() : Ui.borderHi();

        // Pill background.
        java.awt.geom.RoundRectangle2D pill =
                new java.awt.geom.RoundRectangle2D.Float(0, 0, W - 1, H - 1, H / 2f, H / 2f);
        g2.setColor(bg);
        g2.fill(pill);

        g2.setColor(border);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(pill);

        // Bolt icon + label.
        g2.setColor(on ? Color.WHITE : Ui.dim());
        Icon bolt = Icons.icon("bolt", on ? Color.WHITE : Ui.dim(), 16);
        bolt.paintIcon(this, g2, 12, (H - bolt.getIconHeight()) / 2);

        FontMetrics fm = g2.getFontMetrics(getFont());
        String label = "I'm a Power User";
        g2.drawString(label, 36, fm.getAscent() + (H - fm.getHeight()) / 2);

        // Switch knob on the right.
        int knobR = (H - 12) / 2;
        int kx = on ? (W - 12 - knobR) : (W - 12 - knobR);
        int ky = H / 2;
        g2.setColor(on ? Color.WHITE : Ui.faint());
        g2.fillOval(kx - knobR, ky - knobR, knobR * 2, knobR * 2);
        if (on) {
            g2.setColor(Ui.brand());
            g2.fillOval(kx - knobR + 3, ky - knobR + 3, knobR * 2 - 6, knobR * 2 - 6);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    /** Wire the toggle to the host. */
    public void onChange(Runnable onToggle) {
        addActionListener((ActionEvent e) -> onToggle.run());
    }
}
