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

package io.uvlauncher.java;

import io.uvlauncher.util.AppPaths;
import io.uvlauncher.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Auto-detects installed Java installations and recommends the right JVM for a
 * given Minecraft version.
 *
 * <p>Minecraft version → required Java major version:
 * <ul>
 *   <li>≤ 1.17 → Java 8</li>
 *   <li>1.18 – 1.20.4 → Java 17</li>
 *   <li>≥ 1.20.5 → Java 21</li>
 * </ul>
 *
 * <p>Detection scans common install locations per OS plus any JDKs under the
 * launcher's managed {@code java/} directory.
 */
public final class JavaDetector {

    private JavaDetector() {}

    /** Required Java major version for a Minecraft version id. */
    public static int requiredMajor(String mcVersion) {
        if (mcVersion == null || mcVersion.isBlank()) return 17;
        try {
            String v = mcVersion.split("[.\\-]")[0] + "." + mcVersion.split("[.\\-]")[1];
            int major = Integer.parseInt(v.split("\\.")[1]);
            int minor = Integer.parseInt(v.split("\\.")[0]);
            // Snapshots like 24wXX use a different scheme; default to 17.
            if (mcVersion.startsWith("2") && mcVersion.contains("w")) return 21;
            if (minor > 20 || (minor == 20 && major >= 5)) return 21;
            if (minor >= 18) return 17;
            return 8;
        } catch (Exception e) {
            return 17;
        }
    }

    /** Detect all installed Java installations. */
    public static List<Map<String, Object>> detect() {
        List<Map<String, Object>> out = new ArrayList<>();
        Map<String, String> candidates = new LinkedHashMap<>();

        // Managed JDKs (downloaded by the launcher) take priority.
        addDir(candidates, AppPaths.javaDir());

        // Platform-specific common locations.
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            addEnv(candidates, "ProgramFiles", "Java");
            addEnv(candidates, "ProgramFiles(x86)", "Java");
        } else if (os.contains("mac")) {
            addPath(candidates, "/Library/Java/JavaVirtualMachines");
            addPath(candidates, System.getProperty("user.home") + "/Library/Java/JavaVirtualMachines");
        } else {
            addPath(candidates, "/usr/lib/jvm");
            addPath(candidates, "/usr/java");
            addPath(candidates, "/opt/java");
        }

        // `java` on PATH.
        String onPath = resolveOnPath();
        if (onPath != null) candidates.putIfAbsent("__path__", onPath);

        for (Map.Entry<String, String> e : candidates.entrySet()) {
            String jhome = findJvmHome(e.getValue());
            if (jhome == null) continue;
            String bin = Path.of(jhome, "bin", javaExe()).toString();
            if (!Files.exists(Path.of(bin))) continue;
            Map<String, Object> j = new LinkedHashMap<>();
            j.put("id", e.getKey());
            j.put("path", jhome);
            j.put("bin", bin);
            String version = versionOf(bin);
            j.put("version", version);
            j.put("majorVersion", parseMajor(version));
            j.put("recommended", false);
            out.add(j);
        }
        return out;
    }

    /** Mark the recommended JVM for a given MC version. */
    public static List<Map<String, Object>> detectForVersion(String mcVersion) {
        List<Map<String, Object>> all = detect();
        int required = requiredMajor(mcVersion);
        boolean found = false;
        for (Map<String, Object> j : all) {
            boolean match = ((Number) j.get("majorVersion")).intValue() == required;
            j.put("recommended", match);
            if (match) found = true;
        }
        if (!found && !all.isEmpty()) {
            // Recommend the closest available major.
            Map<String, Object> best = null;
            int bestDiff = Integer.MAX_VALUE;
            for (Map<String, Object> j : all) {
                int diff = Math.abs(((Number) j.get("majorVersion")).intValue() - required);
                if (diff < bestDiff) { bestDiff = diff; best = j; }
            }
            if (best != null) best.put("recommended", true);
        }
        return all;
    }

    private static void addDir(Map<String, String> candidates, Path dir) {
        if (!Files.isDirectory(dir)) return;
        try (var stream = Files.list(dir)) {
            for (Path p : stream.toList()) {
                if (Files.isDirectory(p)) candidates.put("managed:" + p.getFileName(), p.toString());
            }
        } catch (Exception ignored) {}
    }

    private static void addEnv(Map<String, String> candidates, String envVar, String sub) {
        String base = System.getenv(envVar);
        if (base == null) return;
        Path p = Path.of(base, sub);
        addDir(candidates, p);
    }

    private static void addPath(Map<String, String> candidates, String path) {
        addDir(candidates, Path.of(path));
    }

    private static String resolveOnPath() {
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null) return null;
        String exe = javaExe();
        for (String dir : pathEnv.split(java.io.File.pathSeparator)) {
            Path candidate = Path.of(dir, exe);
            if (Files.exists(candidate)) {
                return candidate.toString();
            }
        }
        return null;
    }

    private static String javaExe() {
        return System.getProperty("os.name", "").toLowerCase().contains("win") ? "java.exe" : "java";
    }

    private static String findJvmHome(String javaBin) {
        Path bin = Path.of(javaBin).toAbsolutePath();
        // bin/ is <home>/bin, so home is the parent of bin.
        Path home = bin.getParent();
        if (home != null && home.getParent() != null && Files.exists(home.getParent().resolve("release"))) {
            return home.getParent().toString();
        }
        // On PATH, java is <home>/bin/java → home is bin.getParent().
        return home == null ? null : home.toString();
    }

    private static String versionOf(String javaBin) {
        try {
            Process p = new ProcessBuilder(javaBin, "-version")
                    .redirectErrorStream(true)
                    .start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line = r.readLine();
                p.waitFor(5, TimeUnit.SECONDS);
                if (line != null) return line.trim();
            }
        } catch (Exception e) {
            Log.debug("Java", "Could not run " + javaBin + ": " + e.getMessage());
        }
        return "unknown";
    }

    private static int parseMajor(String versionLine) {
        if (versionLine == null) return 0;
        // Patterns: `openjdk version "17.0.1"`, `java version "1.8.0_402"`, `"21"`
        try {
            int q1 = versionLine.indexOf('"');
            int q2 = versionLine.indexOf('"', q1 + 1);
            if (q1 >= 0 && q2 > q1) {
                String v = versionLine.substring(q1 + 1, q2);
                if (v.startsWith("1.")) return Integer.parseInt(v.split("\\.")[1]);
                return Integer.parseInt(v.split("\\.")[0]);
            }
        } catch (Exception ignored) {}
        return 0;
    }
}
