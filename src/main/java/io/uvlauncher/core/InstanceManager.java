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

package io.uvlauncher.core;

import io.uvlauncher.json.Json;
import io.uvlauncher.util.AppPaths;
import io.uvlauncher.util.IO;
import io.uvlauncher.util.Log;
import io.uvlauncher.util.Uuid;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages Minecraft instances: create, delete, duplicate, rename, custom
 * icons, per-instance notes and per-instance launch overrides (the Power-User
 * per-instance settings). Persisted to {@code store/instances.json} and each
 * instance's runtime files live under {@code instances/<id>/}.
 */
public final class InstanceManager {

    private static final String KEY = "instances";
    private static final List<Map<String, Object>> CACHE = new ArrayList<>();
    private static boolean loaded = false;

    private InstanceManager() {}

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;
        try {
            String raw = IO.readString(AppPaths.instancesFile());
            List<Object> parsed = Json.parseArray(raw);
            if (parsed != null) {
                for (Object o : parsed) {
                    if (o instanceof Map<?, ?> m) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> inst = (Map<String, Object>) m;
                        CACHE.add(inst);
                    }
                }
            }
        } catch (Exception e) {
            Log.warn(KEY, "Could not load instances: " + e.getMessage());
        }
    }

    private static synchronized void persist() {
        IO.writeString(AppPaths.instancesFile(), Json.stringify(CACHE, true));
    }

    public static synchronized List<Map<String, Object>> list() {
        load();
        return new ArrayList<>(CACHE);
    }

    public static synchronized Map<String, Object> get(String id) {
        load();
        return CACHE.stream().filter(i -> id.equals(i.get("id"))).findFirst().orElse(null);
    }

    public static synchronized Map<String, Object> create(String name, String version, String loader) {
        load();
        Map<String, Object> inst = new LinkedHashMap<>();
        String id = Uuid.random();
        long now = System.currentTimeMillis();
        inst.put("id", id);
        inst.put("name", name);
        inst.put("version", version);
        inst.put("loader", loader == null ? "vanilla" : loader);
        inst.put("icon", null);
        inst.put("note", "");
        inst.put("createdAt", now);
        inst.put("updatedAt", now);
        inst.put("overrides", defaultOverrides(Preferences.load().defaultMemory()));
        // Create the instance runtime directory.
        AppPaths.ensureDirs(instanceDir(id));
        CACHE.add(inst);
        persist();
        Log.info(KEY, "Created instance '" + name + "' (" + version + ")");
        return inst;
    }

    public static synchronized boolean delete(String id) {
        load();
        boolean removed = CACHE.removeIf(i -> id.equals(i.get("id")));
        if (removed) {
            persist();
            IO.deleteRecursively(instanceDir(id));
            Log.info(KEY, "Deleted instance " + id);
        }
        return removed;
    }

    public static synchronized Map<String, Object> duplicate(String id) {
        load();
        Map<String, Object> src = get(id);
        if (src == null) return null;
        Map<String, Object> copy = new LinkedHashMap<>(src);
        String newId = Uuid.random();
        copy.put("id", newId);
        copy.put("name", (String) src.get("name") + " (copy)");
        copy.put("createdAt", System.currentTimeMillis());
        copy.put("updatedAt", System.currentTimeMillis());
        AppPaths.ensureDirs(instanceDir(newId));
        CACHE.add(copy);
        persist();
        Log.info(KEY, "Duplicated instance " + id + " → " + newId);
        return copy;
    }

    public static synchronized boolean rename(String id, String newName) {
        load();
        Map<String, Object> inst = get(id);
        if (inst == null) return false;
        inst.put("name", newName);
        inst.put("updatedAt", System.currentTimeMillis());
        persist();
        return true;
    }

    public static synchronized boolean setIcon(String id, String dataUrl) {
        load();
        Map<String, Object> inst = get(id);
        if (inst == null) return false;
        inst.put("icon", dataUrl);
        inst.put("updatedAt", System.currentTimeMillis());
        persist();
        return true;
    }

    public static synchronized boolean setNote(String id, String note) {
        load();
        Map<String, Object> inst = get(id);
        if (inst == null) return false;
        inst.put("note", note);
        inst.put("updatedAt", System.currentTimeMillis());
        persist();
        return true;
    }

    public static synchronized boolean updateOverrides(String id, Map<String, Object> overrides) {
        load();
        Map<String, Object> inst = get(id);
        if (inst == null) return false;
        inst.put("overrides", overrides);
        inst.put("updatedAt", System.currentTimeMillis());
        persist();
        return true;
    }

    public static Path instanceDir(String id) {
        return AppPaths.instancesDir().resolve(id);
    }

    public static Map<String, Object> defaultOverrides(int memoryGb) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("memory", memoryGb);
        o.put("jvmArgs", "");
        o.put("env", new LinkedHashMap<String, String>());
        o.put("gameArgs", "");
        o.put("javaPath", "");
        o.put("javaVersion", "");
        return o;
    }

    /** Import/export helpers for instance .zip manifests. */
    public static synchronized Map<String, Object> exportManifest(String id) {
        load();
        Map<String, Object> inst = get(id);
        if (inst == null) return null;
        Map<String, Object> manifest = new LinkedHashMap<>();
        manifest.put("format", "uv-instance");
        manifest.put("version", 1);
        manifest.put("instance", inst);
        return manifest;
    }
}
