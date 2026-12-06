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

package io.uvlauncher.version;

import io.uvlauncher.json.Json;
import io.uvlauncher.util.AppPaths;
import io.uvlauncher.util.Http;
import io.uvlauncher.util.IO;
import io.uvlauncher.util.Log;

import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mojang version manifest + loader registry.
 *
 * <p>Fetches {@code https://launchermeta.mojang.com/mc/game/version_manifest.json}
 * (releases + snapshots + betas/alphas), caches it locally, and exposes filtered
 * lists. The Power-User "show experimental/old snapshots" toggle is honored here.
 */
public final class VersionManifest {

    private static final String URL = "https://launchermeta.mojang.com/mc/game/version_manifest.json";
    private static final Path CACHE = AppPaths.dataDir().resolve("version_manifest.json");

    private static volatile Map<String, Object> cached;
    private static volatile long fetchedAt;

    private VersionManifest() {}

    /** Fetch (or use cached) the full manifest. Refreshes if older than 1 hour. */
    public static synchronized Map<String, Object> manifest() {
        long age = System.currentTimeMillis() - fetchedAt;
        if (cached != null && age < 3_600_000L) return cached;

        if (cached == null && CACHE.toFile().exists()) {
            try {
                cached = Json.parseObject(IO.readString(CACHE));
                fetchedAt = System.currentTimeMillis();
                return cached;
            } catch (Exception e) {
                Log.warn("Versions", "Cached manifest unreadable: " + e.getMessage());
            }
        }

        String body = Http.get(URL);
        if (body == null) {
            if (cached != null) return cached;
            throw new IllegalStateException("Could not fetch Mojang version manifest (offline?)");
        }
        cached = Json.parseObject(body);
        fetchedAt = System.currentTimeMillis();
        IO.writeString(CACHE, body);
        Log.info("Versions", "Fetched version manifest (" + versions().size() + " versions)");
        return cached;
    }

    /** All versions of a given type. */
    public static List<Map<String, Object>> ofType(String type) {
        List<Map<String, Object>> out = new ArrayList<>();
        Object versions = manifest().get("versions");
        if (versions instanceof List<?> list) {
            for (Object o : list) {
                if (o instanceof Map<?, ?> m) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> v = (Map<String, Object>) m;
                    if (type.equals(v.get("type"))) out.add(v);
                }
            }
        }
        return out;
    }

    /** Latest release version id, e.g. "1.21.1". */
    public static String latestRelease() {
        Object latest = manifest().get("latest");
        if (latest instanceof Map<?, ?> m) {
            return String.valueOf(m.get("release"));
        }
        return null;
    }

    /**
     * Filtered list for the UI. When {@code showExperimental} is false, only
     * releases are returned (clean/simple view). When true, snapshots, betas
     * and alphas are included (Power-User view).
     */
    public static List<Map<String, Object>> forUi(boolean showExperimental) {
        List<Map<String, Object>> out = new ArrayList<>();
        out.addAll(ofType("release"));
        if (showExperimental) {
            out.addAll(ofType("snapshot"));
            out.addAll(ofType("beta"));
            out.addAll(ofType("alpha"));
        }
        return out;
    }

    /** Fetch a specific version's full JSON (downloads, dependencies, etc.). */
    public static Map<String, Object> versionJson(String versionId) {
        String url = (String) manifest().get("url");
        String base = url.replace("${versionId}", versionId);
        String body = Http.get(base);
        if (body == null) throw new IllegalStateException("Could not fetch version " + versionId);
        return Json.parseObject(body);
    }

    /** Loader registry: Fabric, Forge, Quilt, NeoForge, OptiFine. */
    public static List<Map<String, Object>> loaders() {
        List<Map<String, Object>> loaders = new ArrayList<>();
        loaders.add(loader("vanilla", "Vanilla", "Official Mojang builds, no mods.",
                List.of(latestRelease() == null ? "1.21.1" : latestRelease())));
        loaders.add(loader("fabric", "Fabric",
                "Lightweight, fast mod loader with a huge mod ecosystem.",
                List.of("0.16.1", "0.15.11", "0.14.21")));
        loaders.add(loader("forge", "Forge",
                "The classic, full-featured mod loader.",
                List.of("1.20.1-47.2.0", "1.19.2-43.2.0", "1.18.2-40.2.3")));
        loaders.add(loader("neoforge", "NeoForge",
                "Forge's modern fork, actively maintained.",
                List.of("20.4.70-beta", "20.4.65-beta", "1.20.1-28.2.3")));
        loaders.add(loader("quilt", "Quilt",
                "Lightweight loader focused on modding performance.",
                List.of("0.18.0", "0.17.0", "0.16.0")));
        loaders.add(loader("optifine", "OptiFine",
                "Performance & graphics mod (also a loader). Supports Iris shaders.",
                List.of("H1", "G1", "F1")));
        return loaders;
    }

    private static Map<String, Object> loader(String id, String name, String desc, List<String> versions) {
        Map<String, Object> l = new LinkedHashMap<>();
        l.put("id", id);
        l.put("name", name);
        l.put("description", desc);
        l.put("versions", versions);
        return l;
    }
}
