package io.uvlauncher;

import io.uvlauncher.core.Preferences;
import io.uvlauncher.core.Settings;
import io.uvlauncher.server.HttpApi;
import io.uvlauncher.ui.DarkTheme;
import io.uvlauncher.ui.MainWindow;
import io.uvlauncher.util.Log;

import javax.swing.*;

/**
 * UV-Launcher entry point.
 *
 * <p>Boots the launcher: resolves the data directory, loads preferences and
 * settings, installs the modern dark Swing theme, then opens the desktop UI on
 * the Event Dispatch Thread. The embedded HTTP API server also starts, exposing
 * the engine (versions, downloads, launch, accounts, mods) over JSON for any
 * programmatic or remote access — but the primary interface is the pure-Java
 * Swing desktop UI (no web pages, no HTML, no CSS).
 */
public final class Main {

    public static void main(String[] args) throws Exception {
        Log.info("UV-Launcher", "Booting…");

        Preferences preferences = Preferences.load();
        Settings settings = Settings.load();

        // Start the optional HTTP API backend (engine access over JSON).
        try {
            int port = resolvePort(args);
            HttpApi api = new HttpApi(port, preferences, settings);
            api.start();
            Log.info("UV-Launcher", "HTTP API listening on http://0.0.0.0:" + port);
        } catch (Exception e) {
            Log.warn("UV-Launcher", "HTTP API disabled: " + e.getMessage());
        }

        // Launch the pure-Java Swing desktop UI on the EDT.
        SwingUtilities.invokeLater(() -> {
            DarkTheme.install();
            MainWindow window = new MainWindow(preferences, settings);
            window.show();
            Log.info("UV-Launcher", "Desktop UI open. Power-User mode: "
                    + (preferences.powerUser() ? "ON" : "OFF"));
        });

        // Keep the JVM alive (the EDT owns the UI lifecycle).
        Thread.currentThread().join();
    }

    private static int resolvePort(String[] args) {
        String env = System.getenv("UV_PORT");
        if (env != null && !env.isBlank()) {
            try { return Integer.parseInt(env.trim()); }
            catch (NumberFormatException ignored) {}
        }
        if (args.length > 0) {
            try { return Integer.parseInt(args[0]); }
            catch (NumberFormatException ignored) {}
        }
        return 8771;
    }
}
