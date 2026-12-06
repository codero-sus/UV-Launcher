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

import javax.swing.*;
import java.awt.*;

/**
 * Base class for views. Holds a content container that gets cleared and rebuilt
 * on each {@link #refresh()}, so views can simply implement {@link #build()}
 * to (re)construct their UI from the latest engine data.
 *
 * <p>The root content panel is a {@link FillPanel} — a {@link GridBagLayout}
 * panel whose {@code add(Component)} override makes each row fill the available
 * width and stack vertically, so views render full-width.
 */
public abstract class BaseView implements View {

    protected final UiHost host;
    protected final JPanel panel;
    private final JPanel content;

    protected BaseView(UiHost host, String title) {
        this.host = host;
        this.panel = new JPanel(new BorderLayout());
        this.panel.setBackground(Ui.bg());
        this.panel.setBorder(new javax.swing.border.EmptyBorder(26, 30, 30, 30));

        // Page header.
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Ui.title(title), BorderLayout.WEST);
        this.panel.add(head, BorderLayout.NORTH);

        this.content = new JPanel(new BorderLayout());
        this.content.setOpaque(false);
        this.panel.add(content, BorderLayout.CENTER);
    }

    /** Access the content area to populate. */
    protected JPanel content() { return content; }

    @Override
    public JPanel getPanel() { return panel; }

    @Override
    public void refresh() {
        content.removeAll();
        JPanel built = build();
        if (built != null) {
            built.setOpaque(false);
            content.add(built, BorderLayout.CENTER);
        }
        content.revalidate();
        content.repaint();
    }

    /** Build (or rebuild) the view content. Return the root panel. */
    protected abstract JPanel build();

    /** A vertical panel whose rows fill the available width. */
    protected JPanel col(int gap) {
        return new FillPanel(gap);
    }

    /** A fill panel: GridBagLayout where each add() fills horizontally. */
    protected static final class FillPanel extends JPanel {
        private final GridBagLayout gbl = new GridBagLayout();
        private int row = 0;
        private final int gap;

        FillPanel(int gap) {
            super(gbl);
            this.gap = gap;
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        public void add(Component c) {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = row++;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            gbc.anchor = GridBagConstraints.NORTH;
            gbc.insets = new Insets(0, 0, gap, 0);
            super.add(c, gbc);
        }
    }
}
