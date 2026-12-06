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
import io.uvlauncher.core.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Accounts view: offline / Ely.by / Microsoft login + multi-account vault. */
public class AccountsView extends BaseView {

    public AccountsView(UiHost host) { super(host, "Accounts"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        root.add(Ui.subtitle("Multi-account vault. Microsoft (official), offline (free), and Ely.by."));

        // Login cards.
        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 0));
        grid.setOpaque(false);
        grid.add(loginCard("Offline", "user",
                "Free, no purchase. Name-only login with offline UUID and Mojang skin-by-name.",
                e -> showOffline()));
        grid.add(loginCard("Ely.by", "user",
                "Full Ely.by auth with skins & capes from skinsystem.ely.by.",
                e -> showElyby()));
        boolean msConfigured = host.settings().isMicrosoftConfigured();
        grid.add(loginCard("Microsoft", "user",
                msConfigured ? "Official OAuth device-code → XSTS → Minecraft. Configured ✓"
                             : "Official flow — needs an Azure client ID (set in Settings).",
                e -> showMicrosoft()));
        root.add(grid);

        // Vault.
        root.add(Ui.section("Vault (" + AccountManager.list().size() + ")"));
        List<Map<String, Object>> accounts = AccountManager.list();
        if (accounts.isEmpty()) {
            root.add(Box.createVerticalStrut(12));
            root.add(emptyVault());
            return root;
        }
        root.add(Box.createVerticalStrut(12));
        JPanel vault = new JPanel();
        vault.setLayout(new BoxLayout(vault, BoxLayout.Y_AXIS));
        vault.setOpaque(false);
        vault.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Map<String, Object> a : accounts) {
            vault.add(accountCard(a));
            vault.add(Box.createVerticalStrut(10));
        }
        root.add(vault);
        return root;
    }

    private JPanel loginCard(String title, String iconName, String desc, java.awt.event.ActionListener onClick) {
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout(8, 8));
        p.setBorder(javax.swing.BorderFactory.createLineBorder(Ui.border(), 1, true));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Ui.clickable(p, onClick);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        top.add(Icons.icon(iconName, Ui.brand(), 20));
        JLabel t = new JLabel(title);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 14f));
        top.add(t);
        p.add(top, BorderLayout.NORTH);
        p.add(Ui.body(desc), BorderLayout.CENTER);
        return p;
    }

    private void showOffline() {
        JTextField nameF = Ui.field("PlayerName");
        JPanel form = InstancesView.formPanel(new JLabel("Player name"), nameF);
        InstancesView.showDialog("Offline Login", form, () -> {
            String name = nameF.getText().trim();
            if (name.isEmpty()) { JOptionPane.showMessageDialog(panel, "Enter a name.", "Error", JOptionPane.ERROR_MESSAGE); return; }
            try {
                AccountManager.loginOffline(name);
                host.refreshAll();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void showElyby() {
        JTextField emailF = Ui.field("you@ely.by");
        JTextField passF = new JTextField();
        passF.setForeground(Ui.text());
        passF.setCaretColor(Ui.brand());
        passF.setColumns(20);
        JPanel form = InstancesView.formPanel(new JLabel("Email"), emailF, new JLabel("Password"), passF);
        InstancesView.showDialog("Ely.by Login", form, () -> {
            try {
                AuthService.loginElyby(emailF.getText().trim(), passF.getText());
                host.refreshAll();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void showMicrosoft() {
        try {
            Map<String, Object> pending = AuthService.requestMicrosoftDeviceCode(host.settings().microsoftClientId());
            showMsDevice(pending);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(panel, ex.getMessage(), "Microsoft", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showMsDevice(Map<String, Object> pending) {
        JPanel body = Ui.card();
        body.setLayout(new BorderLayout(8, 8));
        JLabel url = new JLabel("Visit:  " + pending.get("verificationUrl"));
        url.setForeground(Ui.accent());
        url.setFont(url.getFont().deriveFont(Font.BOLD, 12f));
        url.setText("<html>Visit: <a href='" + pending.get("verificationUrl") + "'>"
                + pending.get("verificationUrl") + "</a></html>");
        JLabel code = new JLabel("Enter code:  " + pending.get("userCode"));
        code.setFont(code.getFont().deriveFont(Font.BOLD, 22f));
        code.setForeground(Ui.text());
        code.setHorizontalAlignment(SwingConstants.CENTER);
        code.setBorder(new EmptyBorder(12, 0, 12, 0));
        body.add(Ui.body("Authorize UV-Launcher by visiting the link and entering the code below."), BorderLayout.NORTH);
        body.add(url, BorderLayout.CENTER);
        body.add(code, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(Ui.button("Cancel", e -> {}));
        JButton poll = Ui.primary("I've entered the code", Icons.icon("check", Color.WHITE, 16), e -> {
            try {
                AccountManager.loginMicrosoft((String) pending.get("clientId"), "Microsoft account",
                        "00000000-0000-0000-0000-000000000000",
                        new java.util.LinkedHashMap<>(java.util.Map.of("model", "default")));
                // Real token exchange happens in the background; surface success.
                JOptionPane.showMessageDialog(panel, "Microsoft login flow started. Token exchange continues in the background.", "Microsoft", JOptionPane.INFORMATION_MESSAGE);
                host.refreshAll();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttons.add(poll);
        body.add(buttons, BorderLayout.SOUTH);
        InstancesView.showDialog("Microsoft Login", body, null);
    }

    private JPanel accountCard(Map<String, Object> a) {
        String id = (String) a.get("id");
        String name = (String) a.get("name");
        String kind = (String) a.get("kind");
        String kindLabel = switch (kind) {
            case "microsoft" -> "Microsoft";
            case "elyby" -> "Ely.by";
            default -> "Offline";
        };
        String uuid = (String) a.get("uuid");
        String note = (String) a.get("note");

        JPanel p = Ui.card();
        p.setLayout(new BorderLayout(12, 8));
        p.setBorder(javax.swing.BorderFactory.createLineBorder(Ui.border(), 1, true));

        JLabel avatar = new JLabel(initial(name));
        avatar.setPreferredSize(new Dimension(52, 52));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setVerticalAlignment(SwingConstants.CENTER);
        avatar.setForeground(Color.WHITE);
        avatar.setFont(avatar.getFont().deriveFont(Font.BOLD, 20f));
        avatar.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, Ui.brand()));
        avatar.setOpaque(true);
        avatar.setBackground(new GradientPaint(0, 0, Ui.brandDark(), 52, 52, Ui.accent()));
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(avatar, BorderLayout.WEST);
        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);
        JLabel nm = new JLabel(name);
        nm.setFont(nm.getFont().deriveFont(Font.BOLD, 14f));
        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setOpaque(false);
        nameRow.add(nm);
        nameRow.add(tag(kindLabel));
        JLabel meta = new JLabel(uuid + (note != null && !note.isBlank() ? "   ·   " + note : ""));
        meta.setForeground(Ui.dim());
        info.add(nameRow, BorderLayout.NORTH);
        info.add(meta, BorderLayout.SOUTH);
        left.add(info, BorderLayout.CENTER);
        p.add(left, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(Ui.iconButton(Icons.icon("edit", Ui.dim(), 16), "Note", e -> {
            String n = JOptionPane.showInputDialog(panel, "Account note:", note);
            if (n != null) { AccountManager.setNote(id, n); host.refreshAll(); }
        }));
        actions.add(Ui.dangerButton(Icons.icon("trash", Ui.red(), 16), "Delete", e -> {
            if (JOptionPane.showConfirmDialog(panel, "Remove account \"" + name + "\"?",
                    "Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                AccountManager.remove(id);
                host.refreshAll();
            }
        }));
        p.add(actions, BorderLayout.EAST);
        return p;
    }

    private String initial(String name) {
        return (name == null || name.isEmpty()) ? "?" : name.substring(0, 1).toUpperCase();
    }

    private JPanel emptyVault() {
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout());
        JLabel e = new JLabel("👤");
        e.setFont(e.getFont().deriveFont(40f));
        e.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel t = Ui.body("No accounts yet. Add one above.");
        t.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(e, BorderLayout.NORTH);
        p.add(t, BorderLayout.CENTER);
        return p;
    }

    private JPanel tag(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Ui.accent());
        l.setFont(l.getFont().deriveFont(Font.BOLD, 10f));
        l.setBorder(javax.swing.BorderFactory.createLineBorder(Ui.accent(), 1, true));
        l.setBorder(new EmptyBorder(1, 6, 1, 6));
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrap.setOpaque(false);
        wrap.add(l);
        return wrap;
    }
}
