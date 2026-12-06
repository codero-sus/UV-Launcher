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

import io.uvlauncher.mod.ModManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Mods view: search & install from Modrinth, enable/disable, update checker. */
public class ModsView extends BaseView {

    public ModsView(UiHost host) { super(host, "Mod Manager"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        root.add(Ui.subtitle("Search and one-click install from Modrinth & CurseForge."));

        // Search bar.
        JPanel bar = Ui.card();
        bar.setLayout(new BorderLayout(8, 8));
        JTextField qF = Ui.field("Search mods…");
        JComboBox<String> loaderF = Ui.select(new String[]{"fabric", "forge", "neoforge", "quilt"});
        JComboBox<String> platF = Ui.select(new String[]{"modrinth", "curseforge"});
        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        inputs.setOpaque(false);
        inputs.add(qF);
        inputs.add(loaderF);
        inputs.add(platF);
        bar.add(inputs, BorderLayout.NORTH);

        JPanel results = new JPanel();
        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setOpaque(false);
        results.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.add(results, BorderLayout.CENTER);

        JButton search = Ui.primary("Search", Icons.icon("search", Color.WHITE, 16), e -> {
            String q = qF.getText();
            String loader = (String) loaderF.getSelectedItem();
            String plat = (String) platF.getSelectedItem();
            results.removeAll();
            try {
                List<Map<String, Object>> mods = ("curseforge".equals(plat))
                        ? ModManager.searchCurseForge(q, loader)
                        : ModManager.searchModrinth(q, loader, "");
                if (mods.isEmpty()) {
                    results.add(Ui.body("No results."));
                } else {
                    for (Map<String, Object> m : mods) {
                        results.add(modRow(m, () -> {
                            try {
                                ModManager.install("default", (String) m.get("versionId"));
                                JOptionPane.showMessageDialog(panel, "Installing " + m.get("name") + "…", "Mods", JOptionPane.INFORMATION_MESSAGE);
                                host.refreshAll();
                            } catch (Exception ex) {
                                JOptionPane.showMessageDialog(panel, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        }));
                        results.add(Box.createVerticalStrut(10));
                    }
                }
            } catch (Exception ex) {
                results.add(Ui.body("Search failed: " + ex.getMessage()));
            }
            results.revalidate();
            results.repaint();
        });
        bar.add(search, BorderLayout.SOUTH);
        root.add(bar);

        root.add(Box.createVerticalStrut(16));
        root.add(Ui.section("Installed"));
        root.add(Ui.body("Installed mods and enable/disable controls appear here. (Mod manager — Power User feature)"));
        return root;
    }

    private JPanel modRow(Map<String, Object> m, Runnable install) {
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout(10, 6));
        p.setBorder(javax.swing.BorderFactory.createLineBorder(Ui.border(), 1, true));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        top.add(Icons.icon("box", Ui.brand(), 22));
        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);
        JLabel nm = new JLabel(String.valueOf(m.get("name")));
        nm.setFont(nm.getFont().deriveFont(Font.BOLD, 13f));
        JLabel desc = Ui.body(String.valueOf(m.getOrDefault("description", "")));
        info.add(nm, BorderLayout.NORTH);
        info.add(desc, BorderLayout.SOUTH);
        top.add(info);
        p.add(top, BorderLayout.NORTH);
        JLabel stats = Ui.hint("Author: " + m.getOrDefault("author", "—") + "   ·   "
                + ((Number) m.getOrDefault("downloads", 0)).longValue() + " downloads");
        p.add(stats, BorderLayout.CENTER);
        p.add(Ui.primary("Install", Icons.icon("download", Color.WHITE, 14), e -> install.run()), BorderLayout.EAST);
        return p;
    }
}
