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
