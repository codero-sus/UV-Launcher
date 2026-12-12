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

import io.uvlauncher.core.AccountManager;
import io.uvlauncher.core.InstanceManager;
import io.uvlauncher.java.JavaDetector;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;

/**
 * Home view — a compact, app-style launch dashboard (TL Legacy style), not a
 * website. Dense, single-window: pick an account + instance, hit the big Run
 * button. No hero banners, no marketing cards, no news.
 */
public class HomeView extends BaseView {

    public HomeView(UiHost host) {
        super(host, "Home", "Pick an account and instance, then launch");
    }

    @Override
    protected JPanel build() {
        List<Map<String, Object>> accounts = AccountManager.list();
        List<Map<String, Object>> instances = InstanceManager.list();

        JPanel root = col(0);

        // ---- Launch panel (the core: compact, dense) ----
        JPanel launch = Ui.card();
        launch.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                Ui.rb(12, Ui.border()), new EmptyBorder(18, 20, 18, 20)));
        launch.setLayout(new BorderLayout(14, 14));

        // Top row: account + instance selectors, side by side.
        JPanel selRow = new JPanel(new GridLayout(1, 2, 14, 0));
        selRow.setOpaque(false);
        selRow.add(accountField(accounts));
        selRow.add(instanceField(instances));
        launch.add(selRow, BorderLayout.NORTH);

        // Center: big Run button + status.
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(runButton(), BorderLayout.CENTER);
        center.add(statusBar(instances), BorderLayout.SOUTH);
        launch.add(center, BorderLayout.CENTER);

        root.add(launch);

        // ---- Bottom: quick compact actions (icon buttons, dense) ----
        root.add(Ui.strut(0, 16));
        root.add(quickBar());

        return root;
    }

    private JPanel accountField(List<Map<String, Object>> accounts) {
        JPanel p = fieldBox("Account");
        JComboBox<String> cb = new JComboBox<>();
        if (accounts.isEmpty()) {
            cb.addItem("No account — offline");
        } else {
            for (Map<String, Object> a : accounts) {
                cb.addItem(str(a, "name") + "  (" + str(a, "kind") + ")");
            }
        }
        cb.setForeground(Ui.text());
        cb.setPreferredSize(new Dimension(0, 34));
        cb.setBorder(Ui.rb(8, Ui.border()));
        p.add(cb, BorderLayout.CENTER);
        return p;
    }

    private JPanel instanceField(List<Map<String, Object>> instances) {
        JPanel p = fieldBox("Instance");
        JComboBox<String> cb = new JComboBox<>();
        if (instances.isEmpty()) {
            cb.addItem("No instances — install a version");
        } else {
            for (Map<String, Object> inst : instances) {
                cb.addItem(str(inst, "name") + "  ·  " + str(inst, "version"));
            }
        }
        cb.setForeground(Ui.text());
        cb.setPreferredSize(new Dimension(0, 34));
        cb.setBorder(Ui.rb(8, Ui.border()));
        ActionListener goInstall = e -> host.navigate("versions");
        cb.addActionListener(e -> {
            if (instances.isEmpty()) host.navigate("versions");
        });
        p.add(cb, BorderLayout.CENTER);
        return p;
    }

    private JPanel fieldBox(String label) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = Ui.hint(label);
        p.add(l, BorderLayout.NORTH);
        return p;
    }

    private JButton runButton() {
        JButton run = new JButton("▶  RUN  Minecraft");
        run.setFont(run.getFont().deriveFont(Font.BOLD, 17f));
        run.setForeground(Color.WHITE);
        run.setBackground(Ui.brandDark());
        run.setBorder(Ui.rb(10, Ui.brandDark()));
        run.setFocusPainted(false);
        run.setContentAreaFilled(false);
        run.setOpaque(true);
        run.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        run.setPreferredSize(new Dimension(0, 52));
        run.setMargin(new Insets(10, 24, 10, 24));
        run.setHorizontalAlignment(SwingConstants.CENTER);
        run.setVerticalAlignment(SwingConstants.CENTER);
        // Hover glow.
        run.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                run.setBackground(Ui.brand()); run.repaint();
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                run.setBackground(Ui.brandDark()); run.repaint();
            }
        });
        run.addActionListener(e -> host.navigate("logs"));
        return run;
    }

    private JPanel statusBar(List<InstanceManager.Instance> instances) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        String javaInfo;
        try {
            int j = JavaDetector.detect().size();
            javaInfo = j + " Java install" + (j == 1 ? "" : "s") + " detected";
        } catch (Exception ex) {
            javaInfo = "No Java detected";
        }
        JLabel info = new JLabel("  " + javaInfo + "  ·  "
                + instances.size() + " instance" + (instances.size() == 1 ? "" : "s") + "  ·  ready to launch");
        info.setForeground(Ui.faint());
        info.setFont(info.getFont().deriveFont(11f));
        info.setBorder(Ui.rb(8, Ui.transparent()));
        bar.add(info, BorderLayout.WEST);

        JButton install = Ui.iconButton(Icons.icon("plus", Ui.text(), 15), "Install a version",
                e -> host.navigate("versions"));
        bar.add(install, BorderLayout.EAST);
        return bar;
    }

    private JPanel quickBar() {
        JPanel bar = Ui.card();
        bar.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                Ui.rb(12, Ui.border()), new EmptyBorder(12, 16, 12, 16)));
        bar.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));

        bar.add(quickAction("Install", "download", "versions"));
        bar.add(quickAction("Instances", "block", "instances"));
        bar.add(quickAction("Accounts", "user", "accounts"));
        bar.add(quickAction("Downloads", "download", "downloads"));
        bar.add(quickAction("Logs", "logs", "logs"));
        return bar;
    }

    private JButton quickAction(String label, String icon, String view) {
        JButton b = new JButton("  " + label);
        b.setIcon(Icons.icon(icon, Ui.dim(), 15));
        b.setForeground(Ui.text());
        b.setBackground(Ui.glass());
        b.setBorder(Ui.rb(8, Ui.border()));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(7, 12, 7, 12));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(Ui.glassHi2()); b.repaint();
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(Ui.glass()); b.repaint();
            }
        });
        b.addActionListener(e -> host.navigate(view));
        return b;
    }

    private static String str(Map<String, Object> m, String key) {
        Object v = m.get(key);
        return v == null ? "" : v.toString();
    }
}
