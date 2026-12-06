package io.uvlauncher.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.stream.Stream;

/** Filesystem helpers. */
public final class IO {

    private IO() {}

    public static String readString(Path p) {
        try {
            return Files.readString(p, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read " + p + ": " + e.getMessage(), e);
        }
    }

    public static void writeString(Path p, String content) {
        try {
            Files.createDirectories(p.getParent());
            Files.writeString(p, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write " + p + ": " + e.getMessage(), e);
        }
    }

    public static byte[] readBytes(Path p) {
        try {
            return Files.readAllBytes(p);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read " + p + ": " + e.getMessage(), e);
        }
    }

    public static long size(Path p) {
        try {
            return Files.size(p);
        } catch (IOException e) {
            return 0L;
        }
    }

    /** Copy a stream to a file (used by the download engine). */
    public static long copy(InputStream in, Path out) {
        try {
            Files.createDirectories(out.getParent());
            long total = 0;
            byte[] buf = new byte[64 * 1024];
            int n;
            try (OutputStream os = Files.newOutputStream(out)) {
                while ((n = in.read(buf)) != -1) {
                    os.write(buf, 0, n);
                    total += n;
                }
            }
            return total;
        } catch (IOException e) {
            throw new RuntimeException("Failed to write " + out + ": " + e.getMessage(), e);
        }
    }

    /** Delete a file or directory tree. No-op if missing. */
    public static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (Stream<Path> walk = Files.walk(p)) {
            walk.sorted(Comparator.reverseOrder()).forEach(f -> {
                try { Files.deleteIfExists(f); }
                catch (IOException ignored) { /* best effort */ }
            });
        } catch (IOException ignored) { /* best effort */ }
    }

    /** Copy a directory tree. */
    public static void copyDir(Path src, Path dst) {
        try (Stream<Path> walk = Files.walk(src)) {
            for (Path s : walk.toList()) {
                Path d = dst.resolve(src.relativize(s).toString());
                if (Files.isDirectory(s)) {
                    Files.createDirectories(d);
                } else {
                    Files.createDirectories(d.getParent());
                    Files.copy(s, d, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to copy " + src + " → " + dst, e);
        }
    }
}
