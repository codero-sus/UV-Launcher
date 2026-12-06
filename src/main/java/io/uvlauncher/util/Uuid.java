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

/**
 * Offline-player UUID generation (Mojang's "OfflinePlayer" format).
 *
 * <p>When a player logs in without a Microsoft account, the server assigns a
 * deterministic UUID derived from the name: the MD5 of {@code "OfflinePlayer:" + name},
 * then the first 12 hex digits become the time_low/time_mid/time_hi_and_version
 * fields and the next 16 become the clock_seq/node fields, producing a valid
 * version-3 style UUID string with dashes.
 */
public final class Uuid {

    private Uuid() {}

    public static String offline(String name) {
        String hex = Hashes.md5Hex("OfflinePlayer:" + name);
        // Mojang format: xxxxxxxx-xxxx-3xxx-yxxx-xxxxxxxxxxxx
        return format(hex);
    }

    private static String format(String hex32) {
        return hex32.substring(0, 8) + "-"
                + hex32.substring(8, 12) + "-"
                + "3" + hex32.substring(13, 16) + "-"
                + hex32.substring(16, 20) + "-"
                + hex32.substring(20, 32);
    }

    /** Generate a random (version-4) UUID, used for instance/account ids. */
    public static String random() {
        java.util.UUID u = java.util.UUID.randomUUID();
        return u.toString();
    }
}
