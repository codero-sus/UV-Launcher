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

import io.uvlauncher.core.Preferences;
import io.uvlauncher.core.Settings;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The main application window. Navigation lives in the <b>top bar</b> (like
 * TLauncher / TL Legacy): a brand on the left, nav tabs across the top, and the
 * ⚡ Power-User toggle on the far right. The content area below uses a
 * {@link CardLayout} to swap between views.
 */
public class MainWindow implements UiHost {

    private final Preferences preferences;
    private final Settings settings;
    private final JFrame frame;
    private final JPanel content;
    private final CardLayout cardLayout = new CardLayout();
    private final Map<String, View> views = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final PowerToggle powerToggle;
    private JPanel navPanel;
    private String current = "home";

    public MainWindow(Preferences preferences, Settings settings) {
        this.preferences = preferences;
        this.settings = settings;

        frame = new JFrame("UV-Launcher");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(940, 640));
        frame.setBackground(Ui.bg());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.bg());
        root.setBorder(new javax.swing.border.EmptyBorder(0, 0, 0, 0));

        root.add(buildTopBar(), BorderLayout.NORTH);

        content = new JPanel(cardLayout);
        content.setBackground(Ui.bg());
        root.add(content, BorderLayout.CENTER);

        frame.setContentPane(root);

        // Build views and register them as cards.
        register("home", new HomeView(this));
        register("instances", new InstancesView(this));
        register("versions", new VersionsView(this));
        register("accounts", new AccountsView(this));
        register("downloads", new DownloadsView(this));
        register("logs", new LogsView(this));
        register("settings", new SettingsView(this));
        // Power-User only views.
        register("mods", new ModsView(this));
        register("worlds", new WorldsView(this));
        register("servers", new ServersView(this));

        // Power toggle.
        powerToggle = new PowerToggle();
        powerToggle.setSelected(preferences.powerUser());
        powerToggle.onChange(() -> {
            preferences.setPowerUser(powerToggle.isSelected());
            refreshAll();
        });
        // Wire the toggle button into the top bar (added after building top bar).
        topBarContainer.add(powerToggle, BorderLayout.EAST);

        applyPowerVisibility();
        navigate("home");
    }

    private JPanel topBarContainer;

    private JPanel buildTopBar() {
        topBarContainer = new JPanel(new BorderLayout());
        topBarContainer.setBackground(Ui.bg1());
        topBarContainer.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.border()));
        topBarContainer.setPreferredSize(new Dimension(0, 58));

        // Left: brand.
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel("⚡");
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 22f));
        logo.setForeground(Ui.brand());
        brand.add(logo);
        JPanel brandText = new JPanel(new BorderLayout());
        brandText.setOpaque(false);
        JLabel name = new JLabel("UV-Launcher");
        name.setFont(name.getFont().deriveFont(Font.BOLD, 15f));
        name.setForeground(Ui.text());
        JLabel sub = new JLabel("Next Gen Minecraft Launcher");
        sub.setFont(sub.getFont().deriveFont(10f));
        sub.setForeground(Ui.faint());
        brandText.add(name, BorderLayout.WEST);
        brandText.add(sub, BorderLayout.SOUTH);
        brand.add(brandText);
        topBarContainer.add(brand, BorderLayout.WEST);

        // Center: nav tabs.
        navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
        navPanel.setOpaque(false);
        addNav(navPanel, "home", "Home", "home");
        addNav(navPanel, "instances", "Instances", "block");
        addNav(navPanel, "versions", "Install", "download");
        addNav(navPanel, "accounts", "Accounts", "user");
        addNav(navPanel, "downloads", "Downloads", "download");
        addNav(navPanel, "logs", "Logs", "logs");
        topBarContainer.add(navPanel, BorderLayout.CENTER);

        // Right: power toggle added later.
        topBarContainer.add(new JPanel(), BorderLayout.EAST);
        return topBarContainer;
    }

    private void addNav(JPanel nav, String id, String label, String iconName) {
        Icon icon = Icons.icon(iconName, Ui.dim(), 16);
        JButton b = new JButton(label);
        b.setIcon(icon);
        b.setForeground(Ui.dim());
        b.setBackground(Ui.transparent());
        b.setBorder(new javax.swing.border.EmptyBorder(6, 12, 6, 12));
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setVerticalAlignment(SwingConstants.CENTER);
        b.addActionListener(e -> navigate(id));
        nav.add(b);
        navButtons.put(id, b);
    }

    private void register(String id, View view) {
        views.put(id, view);
        JPanel panel = view.getPanel();
        panel.setName(id);
        content.add(panel, id);
    }

    @Override
    public void navigate(String viewId) {
        if (!views.containsKey(viewId)) return;
        current = viewId;
        cardLayout.show(content, viewId);
        // Update nav active state.
        navButtons.forEach((id, b) -> {
            boolean active = id.equals(viewId);
            b.setForeground(active ? Ui.brand() : Ui.dim());
            b.setBorder(active
                    ? javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, Ui.brand())
                    : javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        });
        View v = views.get(viewId);
        if (v != null) v.refresh();
    }

    @Override
    public void refreshAll() {
        applyPowerVisibility();
        views.values().forEach(View::refresh);
        // Re-assert current nav styling.
        navButtons.forEach((id, b) -> {
            boolean active = id.equals(current);
            b.setForeground(active ? Ui.brand() : Ui.dim());
            b.setBorder(active
                    ? javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, Ui.brand())
                    : javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        });
    }

    /** Show/hide the power-user-only nav tabs based on the toggle. */
    private void applyPowerVisibility() {
        boolean on = preferences.powerUser();
        if (on && navButtons.get("mods") == null) {
            rebuildNavWithPower();
        } else if (!on) {
            for (String pid : new String[]{"mods", "worlds", "servers"}) {
                JButton b = navButtons.remove(pid);
                if (b != null && navPanel != null) navPanel.remove(b);
            }
            if (navPanel != null) navPanel.revalidate();
        }
    }

    private void rebuildNavWithPower() {
        if (navPanel == null) return;
        addNav(navPanel, "mods", "Mods", "box");
        addNav(navPanel, "worlds", "Worlds", "world");
        addNav(navPanel, "servers", "Servers", "server");
        navPanel.revalidate();
    }

    @Override
    public Preferences preferences() { return preferences; }

    @Override
    public Settings settings() { return settings; }

    public void show() {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
