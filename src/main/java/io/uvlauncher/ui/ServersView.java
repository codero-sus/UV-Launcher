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

/** Server list manager view (Power-User feature). */
public class ServersView extends BaseView {

    public ServersView(UiHost host) { super(host, "Server List"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        root.add(Ui.subtitle("Manage servers and join on launch."));
        root.add(Box.createVerticalStrut(20));
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout());
        JLabel e = new JLabel("🖥️");
        e.setFont(e.getFont().deriveFont(40f));
        e.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel t = Ui.body("Server list manager — add servers and join directly on launch.");
        t.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel todo = Ui.hint("TODO: add/remove servers, address book, join-on-launch.");
        todo.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(e, BorderLayout.NORTH);
        p.add(t, BorderLayout.CENTER);
        p.add(todo, BorderLayout.SOUTH);
        root.add(p);
        return root;
    }
}
