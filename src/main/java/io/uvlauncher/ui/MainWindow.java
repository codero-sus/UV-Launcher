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
 * TLauncher / TL Legacy): a drawn brand logo on the left, pill-style nav tabs
 * across the top, and the ⚡ Power-User toggle on the far right. The content
 * area below uses a {@link CardLayout} to swap between views.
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
    private JPanel navPills;
    private String current = "home";

    public MainWindow(Preferences preferences, Settings settings) {
        this.preferences = preferences;
        this.settings = settings;

        frame = new JFrame("UV-Launcher");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(860, 560));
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
        topBarRight.add(powerToggle, BorderLayout.EAST);

        applyPowerVisibility();
        navigate("home");
    }

    private JPanel topBar;
    private JPanel topBarRight;

    private JPanel buildTopBar() {
        topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Ui.bg1());
        topBar.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.border()));
        topBar.setPreferredSize(new Dimension(0, 54));

        // ---- Left: brand with drawn logo ----
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.add(new LogoMark());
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
        topBar.add(brand, BorderLayout.WEST);

        // ---- Center: nav tabs inside a glass pill strip ----
        navPanel = new JPanel(new BorderLayout());
        navPanel.setOpaque(false);
        navPills = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        navPills.setOpaque(false);
        navPills.setBorder(Ui.rb(10, Ui.border()));
        navPills.setBackground(Ui.bg());
        navPills.setPreferredSize(new Dimension(0, 42));

        addNav(navPills, "home", "Home", "home");
        addNav(navPills, "instances", "Instances", "block");
        addNav(navPills, "versions", "Install", "download");
        addNav(navPills, "accounts", "Accounts", "user");
        addNav(navPills, "downloads", "Downloads", "download");
        addNav(navPills, "logs", "Logs", "logs");

        JPanel navWrap = new JPanel(new BorderLayout());
        navWrap.setOpaque(false);
        navWrap.add(navPills, BorderLayout.CENTER);
        navPanel.add(navWrap, BorderLayout.CENTER);

        // Right: power toggle container.
        topBarRight = new JPanel(new BorderLayout());
        topBarRight.setOpaque(false);
        topBarRight.add(new JPanel(), BorderLayout.WEST);
        topBar.add(topBarRight, BorderLayout.EAST);

        return topBar;
    }

    private void addNav(JPanel nav, String id, String label, String iconName) {
        Icon icon = Icons.icon(iconName, Ui.dim(), 15);
        JButton b = new JButton(label);
        b.setIcon(icon);
        b.setForeground(Ui.dim());
        b.setBackground(Ui.transparent());
        b.setBorder(Ui.rb(7, Ui.transparent()));
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setVerticalAlignment(SwingConstants.CENTER);
        b.setMargin(new Insets(6, 14, 6, 14));
        b.setFont(b.getFont().deriveFont(12.5f));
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
            b.setForeground(active ? Color.WHITE : Ui.dim());
            b.setBackground(active ? Ui.brandDark() : Ui.transparent());
            b.setBorder(Ui.rb(7, active ? Ui.brandDark() : Ui.transparent()));
            b.setFont(b.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN, 12.5f));
        });
        View v = views.get(viewId);
        if (v != null) v.refresh();
    }

    @Override
    public void refreshAll() {
        applyPowerVisibility();
        views.values().forEach(View::refresh);
        navButtons.forEach((id, b) -> {
            boolean active = id.equals(current);
            b.setForeground(active ? Color.WHITE : Ui.dim());
            b.setBackground(active ? Ui.brandDark() : Ui.transparent());
            b.setBorder(Ui.rb(7, active ? Ui.brandDark() : Ui.transparent()));
            b.setFont(b.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN, 12.5f));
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
                if (b != null && navPills != null) navPills.remove(b);
            }
            if (navPills != null) navPills.revalidate();
        }
    }

    private void rebuildNavWithPower() {
        if (navPills == null) return;
        addNav(navPills, "mods", "Mods", "box");
        addNav(navPills, "worlds", "Worlds", "world");
        addNav(navPills, "servers", "Servers", "server");
        navPills.revalidate();
    }

    @Override
    public Preferences preferences() { return preferences; }

    @Override
    public Settings settings() { return settings; }

    public void show() {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * A polished brand mark drawn in pure Java: a rounded gradient square with
     * a bolt glyph, matching the ⚡ identity of UV-Launcher.
     */
    private static final class LogoMark extends JComponent {
        private static final int S = 34;

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(S, S);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0,
                    new Color(0x4C, 0x9A, 0xFF, 255),
                    w, h, new Color(0x7C, 0x3A, 0xED, 255)));
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            // Bolt.
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setFillPaint(Color.WHITE);
            g2.fillPolygon(
                    new int[]{w * 0.58, w * 0.28, w * 0.46, w * 0.38, w * 0.74, w * 0.52},
                    new int[]{h * 0.22, h * 0.62, h * 0.62, h * 0.80, h * 0.42, h * 0.42}, 6);
            g2.dispose();
        }
    }
}
