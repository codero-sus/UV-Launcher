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

/**
 * The contract views use to talk back to the application shell (navigation,
 * global refresh, access to preferences/settings). {@link MainWindow}
 * implements this.
 */
public interface UiHost {
    /** Navigate to a top-bar view id (home, instances, versions, …). */
    void navigate(String viewId);

    /** Re-render every view (used after a global change like the power toggle). */
    void refreshAll();

    /** Current preferences (live). */
    Preferences preferences();

    /** Current settings (live). */
    Settings settings();
}
