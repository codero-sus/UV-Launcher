package io.uvlauncher.ui;

import javax.swing.*;
import java.awt.*;

/** Server list manager view (Power-User feature). */
public class ServersView extends BaseView {

    public ServersView(UiHost host) { super(host, "Server List"); }

    @Override
    protected JPanel build() {
        JPanel root = col(0);
        root.add(Ui.subtitle("Manage servers and join on launch."));
        root.add(Box.createVerticalStrut(20));
        JPanel p = Ui.card();
        p.setLayout(new BorderLayout());
        JLabel e = new JLabel("🖥️");
        e.setFont(e.getFont().deriveFont(40f));
        e.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel t = Ui.body("Server list manager — add servers and join directly on launch.");
        t.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel todo = Ui.hint("TODO: add/remove servers, address book, join-on-launch.");
        todo.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(e, BorderLayout.NORTH);
        p.add(t, BorderLayout.CENTER);
        p.add(todo, BorderLayout.SOUTH);
        root.add(p);
        return root;
    }
}
