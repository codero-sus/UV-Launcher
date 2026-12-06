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
 * Persisted app settings that aren't user "preferences" — specifically the
 * Azure app registration client ID required for Microsoft login, and the
 * CurseForge API key for mod search.
 *
 * <p>The Microsoft client ID ships as a placeholder; the user registers an Azure
 * app and pastes their real client ID via the Settings UI (or the
 * {@code UV_MS_CLIENT_ID} env var). Until then, Microsoft login is UI-ready but
 * will explain the missing client ID clearly.
 */
public final class Settings {

    /** Placeholder client ID — the user must replace this with their own. */
    public static final String PLACEHOLDER_MS_CLIENT_ID = "YOUR_AZURE_APP_CLIENT_ID";

    private final Map<String, Object> data;

    public Settings() {
        this.data = new LinkedHashMap<>();
        String envMs = System.getenv("UV_MS_CLIENT_ID");
        data.put("microsoftClientId", envMs != null && !envMs.isBlank() ? envMs : PLACEHOLDER_MS_CLIENT_ID);
        String envCf = System.getenv("UV_CURSEFORGE_KEY");
        data.put("curseforgeKey", envCf != null && !envCf.isBlank() ? envCf : "");
        data.put("version", 1);
    }

    public static Settings load() {
        Settings s = new Settings();
        try {
            String raw = IO.readString(AppPaths.storeDir().resolve("settings.json"));
            Map<String, Object> parsed = Json.parseObject(raw);
            if (parsed != null) parsed.forEach((k, v) -> s.data.put(k, v));
        } catch (Exception e) {
            Log.debug("Settings", "Could not load settings: " + e.getMessage());
        }
        return s;
    }

    public void save() {
        IO.writeString(AppPaths.storeDir().resolve("settings.json"), Json.stringify(data, true));
    }

    public String microsoftClientId() {
        return str("microsoftClientId", PLACEHOLDER_MS_CLIENT_ID);
    }

    public void setMicrosoftClientId(String value) {
        data.put("microsoftClientId", value == null ? PLACEHOLDER_MS_CLIENT_ID : value);
        save();
    }

    public String curseforgeKey() {
        return str("curseforgeKey", "");
    }

    public void setCurseforgeKey(String value) {
        data.put("curseforgeKey", value == null ? "" : value);
        save();
    }

    public boolean isMicrosoftConfigured() {
        String id = microsoftClientId();
        return id != null && !id.isBlank() && !PLACEHOLDER_MS_CLIENT_ID.equals(id);
    }

    public Map<String, Object> asMap() {
        Map<String, Object> m = new LinkedHashMap<>(data);
        m.put("microsoftConfigured", isMicrosoftConfigured());
        return m;
    }

    private String str(String k, String def) {
        Object v = data.get(k);
        return v instanceof String s ? s : def;
    }
}
