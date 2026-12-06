package io.uvlauncher.ui;

import javax.swing.*;
import java.awt.*;

/** Worlds manager view (Power-User feature). */
public class WorldsView extends BaseView {

    public WorldsView(UiHost host) { super(host, "Worlds"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        root.add(Ui.subtitle("Back up and snapshot your worlds."));
        root.add(Box.createVerticalStrut(20));
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout());
        JLabel e = new JLabel("🌍");
        e.setFont(e.getFont().deriveFont(40f));
        e.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel t = Ui.body("Worlds manager — scans instance saves for backups & snapshots.");
        t.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel todo = Ui.hint("TODO: world scan, backup, restore, and time-stamped snapshots.");
        todo.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(e, BorderLayout.NORTH);
        p.add(t, BorderLayout.CENTER);
        p.add(todo, BorderLayout.SOUTH);
        root.add(p);
        return root;
    }
}
