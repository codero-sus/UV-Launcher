package io.uvlauncher;

import io.uvlauncher.core.Preferences;
import io.uvlauncher.core.Settings;
import io.uvlauncher.server.HttpApi;
import io.uvlauncher.util.Log;

/**
 * UV-Launcher entry point.
 *
 * <p>Boots the launcher: resolves the data directory, loads preferences and
 * settings, then starts the embedded HTTP server which serves both the JSON API
 * and the web UI. The UI is fully usable in any browser (previewable), and the
 * Java core powers versions, downloads, the launch pipeline, accounts, Java
 * detection and mods.
 *
 * <p>Port resolution: {@code UV_PORT} env var → first arg → default 8771.
 */
public final class Main {

    public static void main(String[] args) throws Exception {
        Log.info("UV-Launcher", "Booting…");

        Preferences preferences = Preferences.load();
        Settings settings = Settings.load();

        int port = resolvePort(args);
        HttpApi api = new HttpApi(port, preferences, settings);
        api.start();

        Log.info("UV-Launcher", "Ready. Open the UI at: http://localhost:" + port);
        Log.info("UV-Launcher", "Power-User mode: " + (preferences.powerUser() ? "ON" : "OFF"));

        // Keep the JVM alive serving requests.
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
