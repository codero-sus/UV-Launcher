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
