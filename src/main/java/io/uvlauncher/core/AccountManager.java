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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Multi-account vault: add/remove/switch accounts, per-account notes and
 * profiles. Supports three account kinds:
 * <ul>
 *   <li><b>offline</b> — name-only login, deterministic offline UUID, Mojang skin-by-name</li>
 *   <li><b>elyby</b> — Ely.by authserver login, skins/capes via skinsystem.ely.by</li>
 *   <li><b>microsoft</b> — full OAuth device-code → XSTS → Minecraft flow (UI-ready,
 *       needs an Azure client ID)</li>
 * </ul>
 *
 * <p>The Microsoft device-code flow is implemented in {@code AuthService}; this
 * class handles persistence and the vault itself.
 */
public final class AccountManager {

    private static final String KEY = "accounts";
    private static final List<Map<String, Object>> CACHE = new ArrayList<>();
    private static boolean loaded = false;

    private AccountManager() {}

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;
        try {
            String raw = IO.readString(AppPaths.accountsFile());
            List<Object> parsed = Json.parseArray(raw);
            if (parsed != null) {
                for (Object o : parsed) {
                    if (o instanceof Map<?, ?> m) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> acc = (Map<String, Object>) m;
                        CACHE.add(acc);
                    }
                }
            }
        } catch (Exception e) {
            Log.warn(KEY, "Could not load accounts: " + e.getMessage());
        }
    }

    private static synchronized void persist() {
        IO.writeString(AppPaths.accountsFile(), Json.stringify(CACHE, true));
    }

    public static synchronized List<Map<String, Object>> list() {
        load();
        return new ArrayList<>(CACHE);
    }

    public static synchronized Map<String, Object> get(String id) {
        load();
        return CACHE.stream().filter(a -> id.equals(a.get("id"))).findFirst().orElse(null);
    }

    /* ------------------------------------------------------------------ */
    /* Offline login                                                       */
    /* ------------------------------------------------------------------ */

    public static synchronized Map<String, Object> loginOffline(String name) {
        load();
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) throw new IllegalArgumentException("Name is required");
        // Reuse an existing offline account with the same uuid if present.
        String uuid = Uuid.offline(clean);
        for (Map<String, Object> a : CACHE) {
            if ("offline".equals(a.get("kind")) && uuid.equals(a.get("uuid"))) {
                return a;
            }
        }
        Map<String, Object> acc = baseAccount("offline", clean, uuid);
        acc.put("profile", profileFromMojangByName(clean, uuid));
        CACHE.add(acc);
        persist();
        Preferences.load().setLastAccountId(acc.get("id").toString());
        Log.info(KEY, "Offline login '" + clean + "' → " + uuid);
        return acc;
    }

    /* ------------------------------------------------------------------ */
    /* Ely.by login                                                        */
    /* ------------------------------------------------------------------ */

    /**
     * Ely.by login. The actual authserver round-trip is performed by
     * {@code AuthService}; here we just store the resulting token/profile.
     */
    public static synchronized Map<String, Object> loginElyby(String token, String name, String uuid, Map<String, Object> profile) {
        load();
        Map<String, Object> acc = baseAccount("elyby", name, uuid);
        acc.put("elybyToken", token);
        acc.put("profile", profile);
        CACHE.add(acc);
        persist();
        Preferences.load().setLastAccountId(acc.get("id").toString());
        Log.info(KEY, "Ely.by login '" + name + "'");
        return acc;
    }

    /* ------------------------------------------------------------------ */
    /* Microsoft login                                                     */
    /* ------------------------------------------------------------------ */

    public static synchronized Map<String, Object> loginMicrosoft(String refreshToken, String name, String uuid, Map<String, Object> profile) {
        load();
        Map<String, Object> acc = baseAccount("microsoft", name, uuid);
        acc.put("refreshToken", refreshToken);
        acc.put("profile", profile);
        CACHE.add(acc);
        persist();
        Preferences.load().setLastAccountId(acc.get("id").toString());
        Log.info(KEY, "Microsoft login '" + name + "'");
        return acc;
    }

    /* ------------------------------------------------------------------ */
    /* Vault operations                                                    */
    /* ------------------------------------------------------------------ */

    public static synchronized boolean remove(String id) {
        load();
        boolean removed = CACHE.removeIf(a -> id.equals(a.get("id")));
        if (removed) persist();
        return removed;
    }

    public static synchronized boolean setNote(String id, String note) {
        load();
        Map<String, Object> acc = get(id);
        if (acc == null) return false;
        acc.put("note", note);
        acc.put("updatedAt", System.currentTimeMillis());
        persist();
        return true;
    }

    public static synchronized boolean setSkin(String id, String skinUrl, Boolean slim) {
        load();
        Map<String, Object> acc = get(id);
        if (acc == null) return false;
        @SuppressWarnings("unchecked")
        Map<String, Object> profile = acc.get("profile") instanceof Map
                ? (Map<String, Object>) acc.get("profile")
                : new LinkedHashMap<>();
        profile.put("skinUrl", skinUrl);
        if (slim != null) profile.put("slim", slim);
        acc.put("profile", profile);
        acc.put("updatedAt", System.currentTimeMillis());
        persist();
        return true;
    }

    private static Map<String, Object> baseAccount(String kind, String name, String uuid) {
        Map<String, Object> acc = new LinkedHashMap<>();
        acc.put("id", Uuid.random());
        acc.put("kind", kind);
        acc.put("name", name);
        acc.put("uuid", uuid);
        acc.put("note", "");
        acc.put("createdAt", System.currentTimeMillis());
        acc.put("updatedAt", System.currentTimeMillis());
        return acc;
    }

    /**
     * Fetch a profile (skin URL) for an offline account by name from Mojang's
     * public profile API. Returns a profile map with skinUrl when found; on any
     * failure returns an empty profile so login still succeeds offline.
     */
    private static Map<String, Object> profileFromMojangByName(String name, String uuid) {
        Map<String, Object> profile = new LinkedHashMap<>();
        try {
            String url = "https://sessionserver.mojang.com/session/minecraft/profile/" + uuid;
            String body = Http.get(url);
            if (body != null) {
                Map<String, Object> parsed = Json.parseObject(body);
                if (parsed != null && parsed.get("properties") instanceof List<?> props) {
                    for (Object p : props) {
                        if (p instanceof Map<?, ?> pm) {
                            String k = String.valueOf(pm.get("name"));
                            if ("skin".equals(k)) {
                                profile.put("skinUrl", pm.get("value"));
                                Object slim = pm.get("signature");
                                profile.put("slim", slim != null);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.debug(KEY, "Mojang skin fetch for '" + name + "' failed (offline ok): " + e.getMessage());
        }
        profile.putIfAbsent("model", "default");
        return profile;
    }
}
