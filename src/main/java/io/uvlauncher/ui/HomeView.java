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
import io.uvlauncher.core.Preferences;
import io.uvlauncher.java.JavaDetector;
import io.uvlauncher.version.VersionManifest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Home view: hero banner, quick stats, and quick-action cards. */
public class HomeView extends BaseView {

    public HomeView(UiHost host) { super(host, "Home"); }

    @Override
    protected JPanel build() {
        int instCount = InstanceManager.list().size();
        int accCount = AccountManager.list().size();
        int versions = countVersions();
        int javaCount = safeJava();

        JPanel root = col(0);

        // Hero banner.
        JPanel hero = new HeroPanel();
        hero.setBorder(new EmptyBorder(26, 28, 26, 28));
        JLabel h1 = new JLabel("Welcome back, Minecraftr ⚡");
        h1.setFont(h1.getFont().deriveFont(Font.BOLD, 24f));
        h1.setForeground(Ui.text());
        JLabel p = new JLabel("UV-Launcher is a free, open, cross-platform Minecraft launcher. Fast, "
                + "beautiful and simple — flip the ⚡ Power-User toggle for deep control.");
        p.setForeground(Ui.dim());
        p.setFont(p.getFont().deriveFont(13f));
        JPanel heroText = new JPanel(new BorderLayout());
        heroText.setOpaque(false);
        heroText.add(h1, BorderLayout.NORTH);
        heroText.add(p, BorderLayout.SOUTH);
        hero.add(heroText);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(Ui.primary("New Instance", Icons.icon("plus", Color.WHITE, 16),
                e -> host.navigate("instances")));
        actions.add(Ui.button("My Instances", Icons.icon("block", Ui.text(), 16),
                e -> host.navigate("instances")));
        hero.add(actions, BorderLayout.SOUTH);
        root.add(hero);

        // Stats grid.
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(20, 0, 20, 0));
        stats.add(stat(String.valueOf(instCount), "Instances"));
        stats.add(stat(String.valueOf(accCount), "Accounts"));
        stats.add(stat(String.valueOf(versions), "Versions"));
        stats.add(stat(String.valueOf(javaCount), "Java Installs"));
        root.add(stats);

        // Quick actions.
        root.add(Ui.section("Quick Actions"));
        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 0));
        grid.setOpaque(false);
        grid.add(quickCard("Install a Version", "download",
                "Pick a release, snapshot, or a loader (Fabric, Forge, NeoForge, Quilt, OptiFine).",
                e -> host.navigate("versions")));
        grid.add(quickCard("Switch Account", "user",
                "Microsoft, offline, or Ely.by — multiple accounts in one vault.",
                e -> host.navigate("accounts")));
        grid.add(quickCard("Downloads", "download",
                "Parallel, resumable, sha1-verified downloads with live progress.",
                e -> host.navigate("downloads")));
        root.add(grid);

        root.add(Ui.section("News"));
        JPanel news = Ui.card();
        news.setLayout(new BorderLayout());
        JLabel t = new JLabel("UV-Launcher v0.1.0");
        t.setFont(t.getFont().deriveFont(Font.BOLD, 15f));
        JLabel d = Ui.body("First milestone is live: instance management, version engine, download & "
                + "launch pipeline, offline + Ely.by accounts, and a Power-User suite. Microsoft login is "
                + "UI-ready — add your Azure client ID in Settings.");
        news.add(t, BorderLayout.NORTH);
        news.add(d, BorderLayout.CENTER);
        root.add(news);

        return root;
    }

    private int countVersions() {
        try {
            return VersionManifest.forUi(host.preferences().showExperimentalVersions()).size();
        } catch (Exception e) {
            return 3;
        }
    }

    private int safeJava() {
        try { return JavaDetector.detect().size(); }
        catch (Exception e) { return 0; }
    }

    private JPanel stat(String val, String label) {
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout());
        JLabel v = new JLabel(val);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 26f));
        v.setForeground(Ui.brand());
        JLabel l = new JLabel(label);
        l.setForeground(Ui.dim());
        JPanel vp = new JPanel(new BorderLayout());
        vp.setOpaque(false);
        vp.add(v, BorderLayout.NORTH);
        vp.add(l, BorderLayout.SOUTH);
        p.add(vp, BorderLayout.CENTER);
        return p;
    }

    private JPanel quickCard(String title, String iconName, String desc, java.awt.event.ActionListener onClick) {
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout(8, 8));
        p.setBorder(javax.swing.BorderFactory.createLineBorder(Ui.border(), 1, true));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Ui.clickable(p, onClick);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        top.add(Icons.icon(iconName, Ui.brand(), 22));
        JLabel t = new JLabel(title);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 14f));
        top.add(t);
        p.add(top, BorderLayout.NORTH);
        p.add(Ui.body(desc), BorderLayout.CENTER);
        return p;
    }

    /** A gradient hero panel painted in pure Java. */
    private static final class HeroPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0,
                    new Color(0x1E, 0x3A, 0x8A, 230),
                    w, h, new Color(0x06, 0x8A, 0xB0, 180)));
            g2.fillRoundRect(0, 0, w, h, 16, 16);
            g2.setColor(new Color(0x3B, 0x82, 0xF6, 40));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0.5f, 0.5f, w - 1, h - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
