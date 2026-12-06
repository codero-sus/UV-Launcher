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
import io.uvlauncher.launch.LaunchPipeline;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Instances view: instance cards + create/launch/duplicate/delete and a detail dialog. */
public class InstancesView extends BaseView {

    public InstancesView(UiHost host) { super(host, "Instances"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Ui.subtitle("Create, manage and launch your Minecraft instances."), BorderLayout.WEST);
        JButton newBtn = Ui.primary("New Instance", Icons.icon("plus", Color.WHITE, 16),
                e -> showCreateDialog());
        head.add(newBtn, BorderLayout.EAST);
        root.add(head);

        List<Map<String, Object>> instances = InstanceManager.list();
        if (instances.isEmpty()) {
            root.add(Box.createVerticalStrut(20));
            root.add(emptyState());
            return root;
        }

        root.add(Box.createVerticalStrut(16));
        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 0));
        grid.setOpaque(false);
        for (Map<String, Object> inst : instances) {
            grid.add(instanceCard(inst));
        }
        root.add(grid);
        return root;
    }

    private JPanel instanceCard(Map<String, Object> inst) {
        String id = (String) inst.get("id");
        String name = (String) inst.get("name");
        String version = (String) inst.get("version");
        String loader = (String) inst.getOrDefault("loader", "vanilla");
        String note = (String) inst.get("note");

        JPanel p = Ui.card();
        p.setLayout(new BorderLayout(8, 8));
        p.setBorder(javax.swing.BorderFactory.createLineBorder(Ui.border(), 1, true));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Ui.clickable(p, e -> showDetail(inst));

        // Icon.
        JLabel icon = new JLabel(Icons.icon("block", Ui.brand(), 30));
        icon.setBorder(new EmptyBorder(0, 0, 0, 0));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(icon, BorderLayout.WEST);
        JPanel nameP = new JPanel(new BorderLayout());
        nameP.setOpaque(false);
        JLabel nm = new JLabel(name);
        nm.setFont(nm.getFont().deriveFont(Font.BOLD, 15f));
        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        meta.setOpaque(false);
        meta.add(tag(version));
        if (loader != null && !loader.equals("vanilla")) meta.add(tag(loader, Ui.accent()));
        nameP.add(nm, BorderLayout.NORTH);
        nameP.add(meta, BorderLayout.SOUTH);
        top.add(nameP, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);

        if (note != null && !note.isBlank()) {
            JLabel nl = new JLabel("“" + note + "”");
            nl.setForeground(Ui.faint());
            nl.setFont(nl.getFont().deriveFont(Font.ITALIC, 11f));
            p.add(nl, BorderLayout.CENTER);
        }

        // Actions.
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(12, 0, 0, 0));
        actions.add(Ui.primary("Launch", Icons.icon("play", Color.WHITE, 14),
                e -> launch(id)));
        actions.add(Ui.iconButton(Icons.icon("copy", Ui.dim(), 16), "Duplicate",
                e -> { InstanceManager.duplicate(id); host.refreshAll(); }));
        actions.add(Ui.dangerButton(Icons.icon("trash", Ui.red(), 16), "Delete",
                e -> {
                    if (JOptionPane.showConfirmDialog(panel, "Delete instance \"" + name + "\"? This removes its files.",
                            "Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                        InstanceManager.delete(id);
                        host.refreshAll();
                    }
                }));
        p.add(actions, BorderLayout.SOUTH);
        return p;
    }

    private void launch(String id) {
        Map<String, Object> inst = InstanceManager.get(id);
        if (inst == null) return;
        try {
            LaunchPipeline.launch(inst);
            JOptionPane.showMessageDialog(panel, "Game launch started. See the Logs tab for output.", "Launch", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(panel, "Launch failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showCreateDialog() {
        JTextField nameF = Ui.field("My Instance");
        JComboBox<String> versionF = Ui.select(versionOptions());
        JComboBox<String> loaderF = Ui.select(new String[]{"Vanilla", "Fabric", "Forge", "NeoForge", "Quilt", "OptiFine"});
        JPanel form = formPanel(new JLabel("Name"), nameF,
                new JLabel("Minecraft version"), versionF,
                new JLabel("Loader"), loaderF);
        showDialog("New Instance", form, () -> {
            String name = nameF.getText().trim();
            if (name.isEmpty()) { name = "New Instance"; }
            String version = (String) versionF.getSelectedItem();
            String loader = loaderF.getSelectedItem().toString().toLowerCase();
            InstanceManager.create(name, version, loader);
            host.refreshAll();
        });
    }

    private void showDetail(Map<String, Object> inst) {
        String id = (String) inst.get("id");
        JTextField noteF = Ui.field("Note…");
        noteF.setText((String) inst.getOrDefault("note", ""));

        @SuppressWarnings("unchecked")
        Map<String, Object> ov = inst.get("overrides") instanceof Map
                ? (Map<String, Object>) inst.get("overrides")
                : InstanceManager.defaultOverrides(4);
        JTextField memF = fieldNum((ov.get("memory") instanceof Number n ? n.intValue() : 4));
        JTextField jvmF = Ui.field("-XX:+UseG1GC");
        jvmF.setText((String) ov.getOrDefault("jvmArgs", ""));
        JTextField gameF = Ui.field("--fullscreen");
        gameF.setText((String) ov.getOrDefault("gameArgs", ""));
        JTextField javaF = Ui.field("auto-detect");
        javaF.setText((String) ov.getOrDefault("javaPath", ""));

        JPanel form = formPanel(
                new JLabel("Note"), noteF,
                new JLabel("Memory (GB)"), memF,
                new JLabel("JVM args"), jvmF,
                new JLabel("Game args"), gameF,
                new JLabel("Java path override"), javaF);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(Ui.button("Rename", Icons.icon("edit", Ui.dim(), 16), e -> {
            String n = JOptionPane.showInputDialog(panel, "New name:", inst.get("name"));
            if (n != null && !n.isBlank()) { InstanceManager.rename(id, n); host.refreshAll(); }
        }));
        buttons.add(Ui.button("Repair", Icons.icon("refresh", Ui.dim(), 16), e -> {
            InstanceManager.instanceDir(id); // ensure dir
            JOptionPane.showMessageDialog(panel, "Instance repaired.", "Repair", JOptionPane.INFORMATION_MESSAGE);
        }));
        buttons.add(Ui.primary("Save", Icons.icon("check", Color.WHITE, 16), e -> {
            Map<String, Object> overrides = new java.util.LinkedHashMap<>();
            overrides.put("memory", parseInt(memF.getText(), 4));
            overrides.put("jvmArgs", jvmF.getText());
            overrides.put("gameArgs", gameF.getText());
            overrides.put("javaPath", javaF.getText());
            overrides.put("env", new java.util.LinkedHashMap<String, String>());
            InstanceManager.setNote(id, noteF.getText());
            InstanceManager.updateOverrides(id, overrides);
            host.refreshAll();
        }));

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(form, BorderLayout.NORTH);
        body.add(buttons, BorderLayout.SOUTH);
        showDialog("Instance — " + inst.get("name"), body, null);
    }

    /* ---- helpers shared across views (kept here, package-visible) ---- */

    static JPanel formPanel(Object[] pairs) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        for (int i = 0; i < pairs.length; i += 2) {
            JPanel row = new JPanel(new BorderLayout(8, 4));
            row.setOpaque(false);
            row.add((JComponent) pairs[i], BorderLayout.WEST);
            row.add((JComponent) pairs[i + 1], BorderLayout.CENTER);
            p.add(row);
            if (i + 2 < pairs.length) p.add(Box.createVerticalStrut(12));
        }
        return p;
    }

    static JPanel formPanel(JComponent... items) {
        Object[] pairs = new Object[items.length];
        for (int i = 0; i < items.length; i++) pairs[i] = items[i];
        return formPanel(pairs);
    }

    static JTextField fieldNum(int value) {
        JTextField f = new JTextField(String.valueOf(value));
        f.setForeground(Ui.text());
        return f;
    }

    static int parseInt(String s, int def) {
        try { return Math.max(1, Math.min(64, Integer.parseInt(s.trim()))); }
        catch (Exception e) { return def; }
    }

    static JLabel tag(String text) { return tag(text, Ui.brand()); }

    static JLabel tag(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 10f));
        l.setBorder(new EmptyBorder(2, 8, 2, 8));
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrap.setOpaque(false);
        l.setBorder(javax.swing.BorderFactory.createLineBorder(color, 1, true));
        wrap.add(l);
        return wrap;
    }

    static String[] versionOptions() {
        try {
            return io.uvlauncher.version.VersionManifest.forUi(false).stream()
                    .map(v -> String.valueOf(v.get("id")))
                    .toArray(String[]::new);
        } catch (Exception e) {
            return new String[]{"1.21.1", "1.20.6", "1.20.1"};
        }
    }

    private JPanel emptyState() {
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout());
        JLabel e = new JLabel("📦");
        e.setFont(e.getFont().deriveFont(40f));
        e.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel t = Ui.body("No instances yet. Create your first one to get started.");
        t.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(e, BorderLayout.NORTH);
        p.add(t, BorderLayout.CENTER);
        JButton b = Ui.primary("New Instance", Icons.icon("plus", Color.WHITE, 16), e2 -> showCreateDialog());
        b.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    /** Show a modal dialog with a form and an OK action. */
    static void showDialog(String title, JPanel body, Runnable onOk) {
        final JDialog dlg = new JDialog();
        dlg.setTitle(title);
        dlg.setModal(true);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.bg1());
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 16f));
        head.add(t, BorderLayout.WEST);
        JButton close = Ui.iconButton(Icons.icon("close", Ui.dim(), 16), "Close", e -> dlg.dispose());
        head.add(close, BorderLayout.EAST);
        root.add(head, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        if (onOk != null) {
            JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            foot.setOpaque(false);
            foot.add(Ui.button("Cancel", e -> dlg.dispose()));
            JButton ok = Ui.primary("OK", Icons.icon("check", Color.WHITE, 16), e -> {
                onOk.run();
                dlg.dispose();
            });
            foot.add(ok);
            root.add(foot, BorderLayout.SOUTH);
        }
        dlg.setContentPane(root);
        dlg.setSize(520, 460);
        dlg.setLocationRelativeTo(null);
        dlg.setVisible(true);
    }
}
