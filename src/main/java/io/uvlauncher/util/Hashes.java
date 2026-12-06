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
