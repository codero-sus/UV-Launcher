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

import io.uvlauncher.core.Settings;
import io.uvlauncher.util.AppPaths;

import javax.swing.*;
import java.awt.*;

/** Settings view: Microsoft client ID, CurseForge key, appearance. */
public class SettingsView extends BaseView {

    public SettingsView(UiHost host) { super(host, "Settings"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        root.add(Ui.subtitle("Configure accounts, appearance and Power-User defaults."));
        root.add(Box.createVerticalStrut(16));

        JPanel grid = new JPanel(new GridLayout(0, 1, 16, 0));
        grid.setOpaque(false);

        // Microsoft.
        JPanel ms = Ui.card();
        ms.setLayout(new BorderLayout(8, 8));
        ms.add(Ui.section("Microsoft Account"), BorderLayout.NORTH);
        JTextField msF = Ui.field("your-azure-client-id");
        msF.setText(host.settings().microsoftClientId());
        JLabel status = Ui.body(host.settings().isMicrosoftConfigured()
                ? "✅ Configured — Microsoft login is available."
                : "⚠️ Not configured. Register an Azure app and paste the client ID here.");
        status.setForeground(host.settings().isMicrosoftConfigured() ? Ui.green() : Ui.amber());
        JPanel body = col(8);
        body.add(row("Azure App Client ID", msF));
        body.add(status);
        ms.add(body, BorderLayout.CENTER);
        ms.add(Ui.primary("Save Client ID", Icons.icon("check", Color.WHITE, 16),
                e -> { host.settings().setMicrosoftClientId(msF.getText().trim()); host.refreshAll(); }),
                BorderLayout.SOUTH);
        grid.add(ms);

        // Mods.
        JPanel mods = Ui.card();
        mods.setLayout(new BorderLayout(8, 8));
        mods.add(Ui.section("Mods"), BorderLayout.NORTH);
        JTextField cfF = Ui.field("optional");
        cfF.setText(host.settings().curseforgeKey());
        mods.add(row("CurseForge API Key", cfF), BorderLayout.CENTER);
        mods.add(Ui.primary("Save Key", Icons.icon("check", Color.WHITE, 16),
                e -> { host.settings().setCurseforgeKey(cfF.getText().trim()); host.refreshAll(); }),
                BorderLayout.SOUTH);
        grid.add(mods);

        // Appearance.
        JPanel app = Ui.card();
        app.setLayout(new BorderLayout(8, 8));
        app.add(Ui.section("Appearance"), BorderLayout.NORTH);
        JTextField memF = new JTextField(String.valueOf(host.preferences().defaultMemory()));
        memF.setForeground(Ui.text());
        JCheckBox exp = new JCheckBox("Show experimental versions");
        exp.setOpaque(false);
        exp.setForeground(Ui.dim());
        exp.setSelected(host.preferences().showExperimentalVersions());
        JPanel body2 = col(8);
        body2.add(row("Default memory for new instances (GB)", memF));
        body2.add(exp);
        app.add(body2, BorderLayout.CENTER);
        app.add(Ui.primary("Save", Icons.icon("check", Color.WHITE, 16), e -> {
            host.preferences().setDefaultMemory(InstancesView.parseInt(memF.getText(), 4));
            host.preferences().setShowExperimentalVersions(exp.isSelected());
            host.refreshAll();
        }), BorderLayout.SOUTH);
        grid.add(app);

        root.add(grid);

        // About.
        root.add(Ui.section("About"));
        JPanel about = Ui.card();
        about.setLayout(new BorderLayout());
        JLabel a = Ui.body("UV-Launcher <b>v0.1.0</b> — a free, open, cross-platform Minecraft launcher. "
                + "Data is stored locally at " + AppPaths.dataDir());
        a.setText("<html>UV-Launcher <b>v0.1.0</b> — a free, open, cross-platform Minecraft launcher. "
                + "Data is stored locally at " + AppPaths.dataDir() + "</html>");
        about.add(a, BorderLayout.CENTER);
        root.add(about);
        return root;
    }

    private JPanel row(String label, JComponent field) {
        JPanel r = new JPanel(new BorderLayout(8, 4));
        r.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setForeground(Ui.dim());
        r.add(l, BorderLayout.NORTH);
        r.add(field, BorderLayout.CENTER);
        return r;
    }
}
