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

package io.uvlauncher.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Resolves the launcher's data directory using the OS app-data convention, so
 * data lives under the right per-user location on Windows, macOS and Linux.
 *
 * <p>Resolution order:
 * <ol>
 *   <li>{@code UV_DATA_DIR} env var (explicit override, used in dev/preview)</li>
 *   <li>Windows: {@code %APPDATA%\UV-Launcher}</li>
 *   <li>macOS: {@code ~/Library/Application Support/UV-Launcher}</li>
 *   <li>Linux: {@code ~/.local/share/UV-Launcher} (XDG)</li>
 * </ol>
 */
public final class AppPaths {

    public static final String APP_NAME = "UV-Launcher";
    private static Path dataDir;

    private AppPaths() {}

    public static Path dataDir() {
        if (dataDir != null) return dataDir;
        String override = System.getenv("UV_DATA_DIR");
        if (override != null && !override.isBlank()) {
            dataDir = Paths.get(override).toAbsolutePath().normalize();
        } else {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) {
                String appData = System.getenv("APPDATA");
                String base = appData != null ? appData : System.getProperty("user.home");
                dataDir = Paths.get(base, APP_NAME).toAbsolutePath().normalize();
            } else if (os.contains("mac")) {
                dataDir = Paths.get(System.getProperty("user.home"),
                        "Library", "Application Support", APP_NAME)
                        .toAbsolutePath().normalize();
            } else {
                String xdg = System.getenv("XDG_DATA_HOME");
                String base = (xdg != null && !xdg.isBlank()) ? xdg
                        : Paths.get(System.getProperty("user.home"), ".local", "share").toString();
                dataDir = Paths.get(base, APP_NAME).toAbsolutePath().normalize();
            }
        }
        ensureDirs(dataDir);
        return dataDir;
    }

    /** Instances root. */
    public static Path instancesDir() {
        Path p = dataDir().resolve("instances");
        ensureDirs(p);
        return p;
    }

    /** Downloads cache root. */
    public static Path downloadsDir() {
        Path p = dataDir().resolve("downloads");
        ensureDirs(p);
        return p;
    }

    /** Java installs root. */
    public static Path javaDir() {
        Path p = dataDir().resolve("java");
        ensureDirs(p);
        return p;
    }

    /** Mods cache root. */
    public static Path modsDir() {
        Path p = dataDir().resolve("mods");
        ensureDirs(p);
        return p;
    }

    /** Logs root. */
    public static Path logsDir() {
        Path p = dataDir().resolve("logs");
        ensureDirs(p);
        return p;
    }

    /** Preferences / account store root. */
    public static Path storeDir() {
        Path p = dataDir().resolve("store");
        ensureDirs(p);
        return p;
    }

    public static Path preferencesFile() {
        return storeDir().resolve("preferences.json");
    }

    public static Path accountsFile() {
        return storeDir().resolve("accounts.json");
    }

    public static Path instancesFile() {
        return storeDir().resolve("instances.json");
    }

    public static void ensureDirs(Path p) {
        try {
            Files.createDirectories(p);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create directory " + p + ": " + e.getMessage(), e);
        }
    }
}
