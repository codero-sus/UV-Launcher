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

import javax.swing.JPanel;

/**
 * A top-bar view. Each view owns a Swing panel (added to the main
 * {@link CardLayout}) and can be refreshed to re-read data from the engine.
 */
public interface View {
    /** The panel this view renders into (created once, swapped via CardLayout). */
    JPanel getPanel();

    /** Re-read engine data and re-render. Called on navigation and refreshAll(). */
    void refresh();
}
