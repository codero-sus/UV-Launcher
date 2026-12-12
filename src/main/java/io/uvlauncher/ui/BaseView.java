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
 *
 * <p>Each view gets a polished header: a colored accent bar, the title, and an
 * optional subtitle/description.
 */
public abstract class BaseView implements View {

    protected final UiHost host;
    protected final JPanel panel;
    private final JPanel content;
    private final String subtitleText;

    protected BaseView(UiHost host, String title) {
        this(host, title, null);
    }

    protected BaseView(UiHost host, String title, String subtitleText) {
        this.host = host;
        this.subtitleText = subtitleText;
        this.panel = new JPanel(new BorderLayout());
        this.panel.setBackground(Ui.bg());
        this.panel.setBorder(new javax.swing.border.EmptyBorder(24, 30, 30, 30));

        // ---- Page header with accent bar ----
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JPanel titleBox = new JPanel(new BorderLayout(10, 0));
        titleBox.setOpaque(false);
        titleBox.add(titleBlock(title), BorderLayout.WEST);
        if (subtitleText != null && !subtitleText.isEmpty()) {
            titleBox.add(Ui.subtitle(subtitleText), BorderLayout.EAST);
            ((JLabel) titleBox.getComponent(1)).setVerticalAlignment(SwingConstants.TOP);
        }

        JPanel accentWrap = new JPanel(new BorderLayout());
        accentWrap.setOpaque(false);
        accentWrap.add(titleBox, BorderLayout.WEST);
        // Accent bar on the far left of the header.
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 28));
        accent.setBackground(Ui.brand());
        left.add(accent, BorderLayout.WEST);
        left.add(accentWrap, BorderLayout.CENTER);

        JPanel headWrap = new JPanel(new BorderLayout());
        headWrap.setOpaque(false);
        headWrap.add(left, BorderLayout.WEST);
        headWrap.add(new JPanel(), BorderLayout.CENTER);

        head.add(headWrap, BorderLayout.WEST);
        this.panel.add(head, BorderLayout.NORTH);

        this.content = new JPanel(new BorderLayout());
        this.content.setOpaque(false);
        this.panel.add(content, BorderLayout.CENTER);
    }

    private JComponent titleBlock(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel t = Ui.title(title);
        p.add(t, BorderLayout.WEST);
        return p;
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
