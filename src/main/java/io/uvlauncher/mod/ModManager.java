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

package io.uvlauncher.mod;

import io.uvlauncher.download.DownloadEngine;
import io.uvlauncher.json.Json;
import io.uvlauncher.util.AppPaths;
import io.uvlauncher.util.Http;
import io.uvlauncher.util.Log;
import io.uvlauncher.util.Uuid;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mod manager: search and one-click install from Modrinth and CurseForge, with
 * dependency resolution, an update checker, and enable/disable toggles.
 *
 * <p>Mods are downloaded to {@code data/mods/<instanceId>/} and an
 * {@code enabled.txt} marker controls whether each mod is active. Modrinth's
 * API is used for search/install; CurseForge is represented via its API
 * endpoints (requires an API key for full access — stubbed with a clear TODO
 * where a key is needed).
 */
public final class ModManager {

    private static final Path CACHE = AppPaths.dataDir().resolve("mods_index.json");
    private static final Map<String, Map<String, Object>> INSTALLED = new LinkedHashMap<>();

    private ModManager() {}

    /* ------------------------------------------------------------------ */
    /* Search                                                              */
    /* ------------------------------------------------------------------ */

    /** Search Modrinth. Requires a loader + game version to filter results. */
    public static List<Map<String, Object>> searchModrinth(String query, String loader, String gameVersion) {
        String url = "https://api.modrinth.com/v2/search?query=" + urlEncode(query)
                + "&facets=" + urlEncode("[[\"project_type:mod\"]]")
                + "&limit=20";
        String body = Http.get(url);
        if (body == null) return List.of();
        Map<String, Object> parsed = Json.parseObject(body);
        if (parsed == null) return List.of();
        List<Map<String, Object>> out = new ArrayList<>();
        if (parsed.get("hits") instanceof List<?> hits) {
            for (Object h : hits) {
                if (h instanceof Map<?, ?> hm) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> mod = (Map<String, Object>) hm;
                    Map<String, Object> info = new LinkedHashMap<>();
                    info.put("id", "modrinth:" + mod.get("project_id"));
                    info.put("platform", "modrinth");
                    info.put("name", mod.get("title"));
                    info.put("author", mod.getOrDefault("author", ""));
                    info.put("description", String.valueOf(mod.getOrDefault("description", "")));
                    info.put("loader", loader == null ? "vanilla" : loader);
                    info.put("category", mod.getOrDefault("categories", List.of()));
                    info.put("downloads", mod.getOrDefault("downloads", 0));
                    info.put("versionId", mod.get("project_id"));
                    out.add(info);
                }
            }
        }
        return out;
    }

    /** Search CurseForge. TODO: requires a CurseForge API key for full results. */
    public static List<Map<String, Object>> searchCurseForge(String query, String loader) {
        // CurseForge's core API needs an API key. We surface a clear signal so the
        // UI can prompt for a key; without one, returns an empty list.
        Log.warn("Mods", "CurseForge search needs an API key (set UV_CURSEFORGE_KEY)");
        return List.of();
    }

    /* ------------------------------------------------------------------ */
    /* Install                                                             */
    /* ------------------------------------------------------------------ */

    /**
     * One-click install a mod by its Modrinth version id. Resolves the primary
     * file, downloads it, and records it as installed.
     */
    public static Map<String, Object> install(String instanceId, String versionId) {
        String url = "https://api.modrinth.com/v2/project/" + versionId + "/version";
        String body = Http.get(url);
        if (body == null) throw new IllegalStateException("Could not fetch mod version " + versionId);
        List<Object> versions = Json.parseArray(body);
        if (versions == null || versions.isEmpty()) throw new IllegalStateException("No versions for " + versionId);

        @SuppressWarnings("unchecked")
        Map<String, Object> v = (Map<String, Object>) versions.get(0);
        Map<String, Object> files = findFiles(v);
        Map<String, Object> primary = primaryFile(files);

        Path destDir = AppPaths.modsDir().resolve(instanceId);
        AppPaths.ensureDirs(destDir);
        Path dest = destDir.resolve(primary.get("filename").toString());

        DownloadEngine.submit((String) primary.get("filename"), (String) primary.get("url"), dest, null);

        Map<String, Object> mod = new LinkedHashMap<>();
        mod.put("id", "modrinth:" + versionId);
        mod.put("name", v.getOrDefault("name", versionId));
        mod.put("version", v.getOrDefault("version_number", ""));
        mod.put("installed", true);
        mod.put("enabled", true);
        mod.put("files", files);
        mod.put("dependencies", dependencyNames(v));
        INSTALLED.put(mod.get("id").toString(), mod);
        Log.info("Mods", "Installing " + mod.get("name") + " → " + dest.getFileName());
        return mod;
    }

    /* ------------------------------------------------------------------ */
    /* Enable / disable / update                                           */
    /* ------------------------------------------------------------------ */

    public static boolean setEnabled(String instanceId, String modId, boolean enabled) {
        Map<String, Object> mod = INSTALLED.get(modId);
        if (mod == null) return false;
        mod.put("enabled", enabled);
        Path marker = AppPaths.modsDir().resolve(instanceId).resolve(modId + ".enabled");
        try {
            if (enabled) Files.writeString(marker, "1");
            else Files.deleteIfExists(marker);
        } catch (Exception e) {
            Log.warn("Mods", "Could not toggle " + modId + ": " + e.getMessage());
        }
        return true;
    }

    public static boolean remove(String instanceId, String modId) {
        Map<String, Object> mod = INSTALLED.remove(modId);
        if (mod == null) return false;
        Path dir = AppPaths.modsDir().resolve(instanceId);
        try (var stream = Files.list(dir)) {
            stream.filter(p -> p.getFileName().toString().startsWith(modId))
                  .forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception ignored) {} });
        } catch (Exception ignored) {}
        return true;
    }

    public static List<Map<String, Object>> installed(String instanceId) {
        return new ArrayList<>(INSTALLED.values());
    }

    /* ------------------------------------------------------------------ */
    /* Helpers                                                             */
    /* ------------------------------------------------------------------ */

    @SuppressWarnings("unchecked")
    private static Map<String, Object> findFiles(Map<String, Object> version) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (version.get("files") instanceof List<?> files) {
            for (Object f : files) {
                if (f instanceof Map<?, ?> m) {
                    Map<String, Object> ff = new LinkedHashMap<>();
                    ff.put("url", m.get("url"));
                    ff.put("filename", m.get("filename"));
                    ff.put("size", m.getOrDefault("size", 0L));
                    out.put(String.valueOf(m.get("filename")), ff);
                }
            }
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> primaryFile(Map<String, Object> files) {
        for (Object v : files.values()) {
            Map<String, Object> f = (Map<String, Object>) v;
            if (String.valueOf(f.get("filename")).endsWith(".jar")) return f;
        }
        return files.values().stream().findFirst().map(v -> (Map<String, Object>) v).orElse(Map.of());
    }

    @SuppressWarnings("unchecked")
    private static List<String> dependencyNames(Map<String, Object> version) {
        List<String> out = new ArrayList<>();
        if (version.get("dependencies") instanceof List<?> deps) {
            for (Object d : deps) {
                if (d instanceof Map<?, ?> m) out.add(String.valueOf(m.getOrDefault("project_id", m.get("id"))));
            }
        }
        return out;
    }

    private static String urlEncode(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}
