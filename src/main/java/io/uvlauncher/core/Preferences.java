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

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Persisted application preferences, including the global Power-User toggle.
 * The toggle is the single most important UI switch: OFF = clean simple UI,
 * ON = reveals deep advanced features. It persists across sessions.
 */
public final class Preferences {

    public static final String KEY = "preferences";

    private final Map<String, Object> data;

    public Preferences() {
        this.data = new LinkedHashMap<>();
        // Defaults
        data.put("powerUser", false);
        data.put("showExperimentalVersions", false);
        data.put("defaultMemory", 4);
        data.put("accent", "brand");
        data.put("version", 1);
    }

    /** Load preferences from disk (or return defaults if none exist). */
    public static Preferences load() {
        Preferences p = new Preferences();
        try {
            String raw = IO.readString(AppPaths.preferencesFile());
            Map<String, Object> parsed = Json.parseObject(raw);
            if (parsed != null) {
                parsed.forEach((k, v) -> p.data.put(k, v));
            }
        } catch (Exception e) {
            Log.warn(KEY, "Could not load preferences, using defaults: " + e.getMessage());
        }
        return p;
    }

    /** Persist to disk. */
    public void save() {
        IO.writeString(AppPaths.preferencesFile(), Json.stringify(data, true));
    }

    /* ---- typed accessors ---- */

    public boolean powerUser() {
        return bool("powerUser", false);
    }

    public void setPowerUser(boolean value) {
        data.put("powerUser", value);
        save();
    }

    public boolean showExperimentalVersions() {
        return bool("showExperimentalVersions", false);
    }

    public void setShowExperimentalVersions(boolean value) {
        data.put("showExperimentalVersions", value);
        save();
    }

    public int defaultMemory() {
        return intVal("defaultMemory", 4);
    }

    public void setDefaultMemory(int gb) {
        data.put("defaultMemory", Math.max(1, Math.min(64, gb)));
        save();
    }

    public String accent() {
        return str("accent", "brand");
    }

    public void setAccent(String accent) {
        data.put("accent", accent);
        save();
    }

    public String lastAccountId() {
        return str("lastAccountId", null);
    }

    public void setLastAccountId(String id) {
        data.put("lastAccountId", id);
        save();
    }

    public Map<String, Object> asMap() {
        return new LinkedHashMap<>(data);
    }

    private boolean bool(String k, boolean def) {
        Object v = data.get(k);
        return v instanceof Boolean b ? b : def;
    }

    private int intVal(String k, int def) {
        Object v = data.get(k);
        if (v instanceof Number n) return n.intValue();
        return def;
    }

    private String str(String k, String def) {
        Object v = data.get(k);
        return v instanceof String s ? s : def;
    }
}
