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

import io.uvlauncher.core.InstanceManager;
import io.uvlauncher.version.VersionManifest;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Install Version view: a 3-step wizard (version, loader, name). */
public class VersionsView extends BaseView {

    private JComboBox<String> versionBox;
    private JComboBox<String> loaderBox;
    private JTextField loaderVersionF;
    private JTextField nameF;

    public VersionsView(UiHost host) { super(host, "Install a Version"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        root.add(Ui.subtitle("Choose a Minecraft version and loader. The wizard downloads everything automatically."));

        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 0));
        grid.setOpaque(false);

        // Step 1: version.
        JPanel v = Ui.card();
        v.setLayout(new BorderLayout());
        v.add(Ui.section("1 · Minecraft Version"), BorderLayout.NORTH);
        versionBox = versionSelect();
        JPanel vp = new JPanel(new BorderLayout(8, 8));
        vp.setOpaque(false);
        vp.add(new JLabel("Version"), BorderLayout.NORTH);
        vp.add(versionBox, BorderLayout.CENTER);
        v.add(vp, BorderLayout.CENTER);
        JCheckBox exp = new JCheckBox("Show experimental / old snapshots");
        exp.setForeground(Ui.dim());
        exp.setOpaque(false);
        exp.setSelected(host.preferences().showExperimentalVersions());
        exp.addActionListener(e -> {
            host.preferences().setShowExperimentalVersions(exp.isSelected());
            versionBox.removeAllItems();
            for (String s : versionOptions(exp.isSelected())) versionBox.addItem(s);
            versionBox.revalidate();
            host.refreshAll();
        });
        v.add(exp, BorderLayout.SOUTH);
        grid.add(v);

        // Step 2: loader.
        JPanel l = Ui.card();
        l.setLayout(new BorderLayout());
        l.add(Ui.section("2 · Loader"), BorderLayout.NORTH);
        loaderBox = loaderSelect();
        loaderVersionF = Ui.field("auto (latest)");
        JPanel lp = col(8);
        lp.add(fieldRow("Loader", loaderBox));
        lp.add(fieldRow("Loader version", loaderVersionF));
        l.add(lp, BorderLayout.CENTER);
        grid.add(l);

        // Step 3: name + install.
        JPanel n = Ui.card();
        n.setLayout(new BorderLayout());
        n.add(Ui.section("3 · Instance Name"), BorderLayout.NORTH);
        nameF = Ui.field("e.g. My Fabric World");
        n.add(fieldRow("Instance name", nameF), BorderLayout.CENTER);
        JButton install = Ui.primary("Install", Icons.icon("download", Color.WHITE, 16), e -> install());
        install.setHorizontalAlignment(SwingConstants.CENTER);
        n.add(install, BorderLayout.SOUTH);
        grid.add(n);

        root.add(grid);
        root.add(Ui.hint("Installing creates an instance and queues a download you can track on the Downloads tab."));
        return root;
    }

    private void install() {
        String version = (String) versionBox.getSelectedItem();
        String loader = loaderBox.getSelectedItem().toString().toLowerCase();
        String name = nameF.getText().trim();
        if (name.isEmpty()) name = version + " " + loader;
        try {
            InstanceManager.create(name, version, loader);
            JOptionPane.showMessageDialog(panel, "Version install queued for " + name + ".", "Installing", JOptionPane.INFORMATION_MESSAGE);
            host.refreshAll();
            host.navigate("downloads");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(panel, "Install failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JComboBox<String> versionSelect() {
        JComboBox<String> cb = new JComboBox<>();
        for (String s : versionOptions(host.preferences().showExperimentalVersions())) cb.addItem(s);
        return cb;
    }

    private JComboBox<String> loaderSelect() {
        String[] loaders = new String[]{"Vanilla", "Fabric", "Forge", "NeoForge", "Quilt", "OptiFine"};
        JComboBox<String> cb = new JComboBox<>(loaders);
        return cb;
    }

    private String[] versionOptions(boolean experimental) {
        try {
            List<Map<String, Object>> list = VersionManifest.forUi(experimental);
            return list.stream().map(v -> String.valueOf(v.get("id"))).toArray(String[]::new);
        } catch (Exception e) {
            return new String[]{"1.21.1", "1.20.6", "1.20.1"};
        }
    }

    private JPanel fieldRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setForeground(Ui.dim());
        row.add(l, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }
}
