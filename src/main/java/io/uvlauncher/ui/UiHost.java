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
