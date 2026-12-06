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

/** Worlds manager view (Power-User feature). */
public class WorldsView extends BaseView {

    public WorldsView(UiHost host) { super(host, "Worlds"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        root.add(Ui.subtitle("Back up and snapshot your worlds."));
        root.add(Box.createVerticalStrut(20));
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout());
        JLabel e = new JLabel("🌍");
        e.setFont(e.getFont().deriveFont(40f));
        e.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel t = Ui.body("Worlds manager — scans instance saves for backups & snapshots.");
        t.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel todo = Ui.hint("TODO: world scan, backup, restore, and time-stamped snapshots.");
        todo.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(e, BorderLayout.NORTH);
        p.add(t, BorderLayout.CENTER);
        p.add(todo, BorderLayout.SOUTH);
        root.add(p);
        return root;
    }
}
