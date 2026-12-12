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
import io.uvlauncher.version.VersionManifest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/** Home view: gradient hero banner, stat grid, quick-action cards and news. */
public class HomeView extends BaseView {

    public HomeView(UiHost host) {
        super(host, "Home", "Your launcher command center");
    }

    @Override
    protected JPanel build() {
        int instCount = InstanceManager.list().size();
        int accCount = AccountManager.list().size();
        int versions = countVersions();
        int javaCount = safeJava();

        JPanel root = col(0);

        // ---- Hero banner ----
        JPanel hero = new HeroPanel();
        hero.setBorder(new EmptyBorder(28, 30, 28, 30));

        JLabel h1 = new JLabel("Welcome back, Minecraftr ⚡");
        h1.setFont(h1.getFont().deriveFont(Font.BOLD, 25f));
        h1.setForeground(Color.WHITE);

        JLabel p = new JLabel("UV-Launcher is a free, open, cross-platform Minecraft launcher. "
                + "Fast, beautiful and simple — flip the ⚡ Power-User toggle for deep control.");
        p.setForeground(new Color(0xC8, 0xD4, 0xF0));
        p.setFont(p.getFont().deriveFont(13f));

        JPanel heroText = new JPanel(new BorderLayout(0, 8));
        heroText.setOpaque(false);
        heroText.add(h1, BorderLayout.NORTH);
        heroText.add(p, BorderLayout.SOUTH);
        hero.add(heroText, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        ActionListener newInst = e -> host.navigate("instances");
        actions.add(Ui.primary("New Instance", Icons.icon("plus", Color.WHITE, 16), newInst));
        actions.add(Ui.button("My Instances", Icons.icon("block", new Color(0xE6, 0xEC, 0xF8), 16), newInst));
        hero.add(actions, BorderLayout.SOUTH);
        root.add(hero);

        root.add(Ui.strut(0, 20));

        // ---- Stats grid ----
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(0, 0, 22, 0));
        stats.add(Ui.stat(String.valueOf(instCount), "Instances", "block", Ui.brand()));
        stats.add(Ui.stat(String.valueOf(accCount), "Accounts", "user", Ui.accent()));
        stats.add(Ui.stat(String.valueOf(versions), "Versions", "download", Ui.purple()));
        stats.add(Ui.stat(String.valueOf(javaCount), "Java Installs", "chip", Ui.green()));
        root.add(stats);

        // ---- Quick actions ----
        root.add(Ui.section("Quick Actions"));
        root.add(Ui.strut(0, 12));

        JPanel grid = new JPanel(new GridLayout(0, 3, 14, 0));
        grid.setOpaque(false);
        grid.add(quickCard("Install a Version", "download", Ui.brand(),
                "Pick a release, snapshot, or a loader (Fabric, Forge, NeoForge, Quilt, OptiFine).",
                e -> host.navigate("versions")));
        grid.add(quickCard("Switch Account", "user", Ui.accent(),
                "Microsoft, offline, or Ely.by — multiple accounts in one vault.",
                e -> host.navigate("accounts")));
        grid.add(quickCard("Downloads", "download", Ui.purple(),
                "Parallel, resumable, sha1-verified downloads with live progress.",
                e -> host.navigate("downloads")));
        root.add(grid);

        // ---- News ----
        root.add(Ui.strut(0, 24));
        root.add(Ui.section("News"));
        root.add(Ui.strut(0, 12));
        root.add(newsCard());

        return root;
    }

    private JPanel newsCard() {
        JPanel news = Ui.card();
        news.setLayout(new BorderLayout(10, 10));
        news.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                Ui.rb(12, Ui.border()), new EmptyBorder(18, 18, 18, 18)));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel tag = new JLabel("  NEW");
        tag.setForeground(Color.WHITE);
        tag.setFont(tag.getFont().deriveFont(Font.BOLD, 10f));
        tag.setBorder(Ui.rb(6, Ui.brand()));
        tag.setBackground(Ui.brandDark());
        tag.setBorder(new EmptyBorder(3, 8, 3, 8));
        head.add(tag, BorderLayout.WEST);

        JLabel t = new JLabel("UV-Launcher v0.1.0");
        t.setFont(t.getFont().deriveFont(Font.BOLD, 16f));
        t.setForeground(Ui.text());
        head.add(t, BorderLayout.EAST);
        news.add(head, BorderLayout.NORTH);

        JLabel d = Ui.body("First milestone is live: instance management, version engine, download & "
                + "launch pipeline, offline + Ely.by accounts, and a Power-User suite. Microsoft login is "
                + "UI-ready — add your Azure client ID in Settings.");
        d.setBorder(new EmptyBorder(4, 0, 0, 0));
        news.add(d, BorderLayout.CENTER);
        return news;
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

    private JPanel quickCard(String title, String iconName, Color accent, String desc, ActionListener onClick) {
        JPanel p = Ui.hoverCard();
        p.setLayout(new BorderLayout(8, 8));
        p.setBorder(Ui.rb(12, Ui.border()));
        Ui.clickable(p, onClick);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        // Icon in a tinted rounded square.
        JPanel iconBox = new JPanel(new BorderLayout());
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(36, 36));
        iconBox.setBorder(Ui.rb(9, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 38)));
        iconBox.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 22));
        iconBox.add(Icons.icon(iconName, accent, 20), BorderLayout.CENTER);
        top.add(iconBox);

        JLabel t = new JLabel(title);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 14f));
        t.setForeground(Ui.text());
        top.add(t);
        p.add(top, BorderLayout.NORTH);

        JLabel d = Ui.body(desc);
        d.setBorder(new EmptyBorder(2, 0, 0, 0));
        p.add(d, BorderLayout.CENTER);

        // Arrow affordance.
        JLabel arrow = new JLabel(Icons.icon("arrow-right", Ui.faint(), 18));
        arrow.setBorder(new EmptyBorder(0, 0, 0, 0));
        p.add(arrow, BorderLayout.EAST);
        return p;
    }

    /** A gradient hero panel painted in pure Java with a soft glow. */
    private static final class HeroPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            // Soft glow blobs.
            g2.setColor(new Color(0x4C, 0x9A, 0xFF, 38));
            g2.fillOval(-40, -40, w * 0.6f, h * 0.7f);
            g2.setColor(new Color(0x7C, 0x3A, 0xED, 28));
            g2.fillOval(w * 0.5f, h * 0.2f, w * 0.6f, h * 0.7f);

            // Gradient surface.
            g2.setPaint(new GradientPaint(0, 0,
                    new Color(0x1E, 0x3A, 0x8A, 245),
                    w, h, new Color(0x0F, 0x6E, 0x9A, 220)));
            g2.fillRoundRect(0, 0, w, h, 18, 18);

            // Border.
            g2.setColor(new Color(0x4C, 0x9A, 0xFF, 90));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0.5f, 0.5f, w - 1, h - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
