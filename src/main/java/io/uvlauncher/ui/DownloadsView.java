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

import io.uvlauncher.download.DownloadEngine;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Downloads view: live progress for parallel, resumable, sha1-verified downloads. */
public class DownloadsView extends BaseView {

    public DownloadsView(UiHost host) { super(host, "Downloads"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Ui.subtitle("Parallel, resumable, sha1-verified with mirror fallbacks."), BorderLayout.WEST);
        head.add(Ui.button("Refresh", Icons.icon("refresh", Ui.dim(), 16), e -> host.refreshAll()), BorderLayout.EAST);
        root.add(head);

        List<Map<String, Object>> tasks = DownloadEngine.list();
        root.add(Box.createVerticalStrut(14));
        if (tasks.isEmpty()) {
            JPanel p = Ui.card();
            p.setLayout(new BorderLayout());
            JLabel e = new JLabel("⬇️");
            e.setFont(e.getFont().deriveFont(40f));
            e.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel t = Ui.body("No active downloads.");
            t.setHorizontalAlignment(SwingConstants.CENTER);
            p.add(e, BorderLayout.NORTH);
            p.add(t, BorderLayout.CENTER);
            root.add(p);
            return root;
        }

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        list.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Map<String, Object> t : tasks) {
            list.add(taskRow(t));
            list.add(Box.createVerticalStrut(12));
        }
        root.add(list);
        return root;
    }

    private JPanel taskRow(Map<String, Object> t) {
        String label = (String) t.get("label");
        String status = (String) t.get("status");
        long done = ((Number) t.getOrDefault("bytesDownloaded", 0L)).longValue();
        long total = ((Number) t.getOrDefault("totalBytes", 0L)).longValue();
        double pct = total > 0 ? Math.min(100, (done / (double) total) * 100) : 0;

        JPanel p = Ui.card();
        p.setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        top.add(l, BorderLayout.WEST);
        JLabel st = new JLabel(statusLabel(status) + "   ·   " + fmt(done) + (total > 0 ? " / " + fmt(total) : ""));
        st.setForeground(statusColor(status));
        top.add(st, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) pct);
        bar.setForeground(statusColor(status));
        bar.setBackground(Ui.surface());
        bar.setBorderPainted(false);
        bar.setStringPainted(false);
        bar.setPreferredSize(new Dimension(0, 10));
        p.add(bar, BorderLayout.CENTER);
        return p;
    }

    private String statusLabel(String s) {
        return switch (s) {
            case "done" -> "✓ Done";
            case "error" -> "✕ Error";
            case "paused" -> "Paused";
            case "downloading" -> "Downloading";
            default -> "Pending";
        };
    }

    private Color statusColor(String s) {
        return switch (s) {
            case "done" -> Ui.green();
            case "error" -> Ui.red();
            case "downloading" -> Ui.brand();
            default -> Ui.dim();
        };
    }

    private String fmt(long bytes) {
        if (bytes <= 0) return "0 B";
        String[] u = {"B", "KB", "MB", "GB"};
        int i = (int) (Math.log(bytes) / Math.log(1024));
        return (bytes / Math.pow(1024, i)) + " " + u[i];
    }
}
