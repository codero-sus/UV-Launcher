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

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Hashing helpers for download verification and offline UUID generation. */
public final class Hashes {

    private Hashes() {}

    private static MessageDigest digest(String alg) {
        try {
            return MessageDigest.getInstance(alg);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM does not support " + alg, e);
        }
    }

    /** Lowercase hex SHA-1 of the given bytes. */
    public static String sha1(byte[] data) {
        return HexFormat.of().formatHex(digest("SHA-1").digest(data));
    }

    /** Lowercase hex SHA-1 of a file's contents. */
    public static String sha1File(java.nio.file.Path file) {
        try {
            return HexFormat.of().formatHex(digest("SHA-1").digest(java.nio.file.Files.readAllBytes(file)));
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to hash " + file, e);
        }
    }

    /** Lowercase hex MD5 of the given string (used for offline player UUIDs). */
    public static String md5Hex(String input) {
        return HexFormat.of().formatHex(digest("MD5").digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }

    /** Verify a file's SHA-1 against an expected hex value (case-insensitive). */
    public static boolean verifySha1(java.nio.file.Path file, String expected) {
        if (expected == null || expected.isBlank()) return true;
        return sha1File(file).equalsIgnoreCase(expected.trim());
    }
}
