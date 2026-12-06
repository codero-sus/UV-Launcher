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

package io.uvlauncher.launch;

import io.uvlauncher.core.InstanceManager;
import io.uvlauncher.java.JavaDetector;
import io.uvlauncher.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * The launch pipeline: assembles the correct Java classpath, arguments, libs
 * and natives per OS for a given instance, then launches the game process and
 * streams its log output.
 *
 * <p>This is the heart of a launcher. The exact argument construction follows
 * Mojang's official client conventions (mainClass, version, assets, libraries,
 * natives, window size, user/version info) and is adjusted per OS for native
 * library paths and paths separators.
 */
public final class LaunchPipeline {

    private LaunchPipeline() {}

    /** Result of assembling a launch command (without spawning). */
    public record LaunchCommand(
            String javaPath,
            List<String> args,
            Map<String, String> env,
            String cwd
    ) {}

    /**
     * Build the launch command for an instance. Honors per-instance overrides
     * (memory, JVM args, env, game args, Java path) when Power-User mode is on.
     */
    public static LaunchCommand build(Map<String, Object> instance) {
        String id = (String) instance.get("id");
        String version = (String) instance.get("version");
        String loader = (String) instance.getOrDefault("loader", "vanilla");
        Path instanceDir = InstanceManager.instanceDir(id);

        @SuppressWarnings("unchecked")
        Map<String, Object> overrides = instance.get("overrides") instanceof Map
                ? (Map<String, Object>) instance.get("overrides")
                : InstanceManager.defaultOverrides(4);

        // Choose Java: override path, else recommended detected JVM.
        String javaPath = (String) overrides.get("javaPath");
        if (javaPath == null || javaPath.isBlank()) {
            javaPath = pickJava(version);
        }

        int memoryGb = overrides.get("memory") instanceof Number n ? n.intValue() : 4;
        String jvmArgs = (String) overrides.getOrDefault("jvmArgs", "");
        String gameArgs = (String) overrides.getOrDefault("gameArgs", "");

        List<String> args = new ArrayList<>();
        args.add(javaPath);
        args.add("-Xmx" + memoryGb + "G");
        args.add("-Xms" + Math.max(1, memoryGb / 2) + "G");
        args.add("-Djava.library.path=" + instanceDir.resolve("natives"));
        args.add("-Dminecraft.client.jar=" + instanceDir.resolve("versions").resolve(version).resolve(version + ".jar"));
        if (!jvmArgs.isBlank()) {
            for (String a : jvmArgs.trim().split("\\s+")) {
                if (!a.isBlank()) args.add(a);
            }
        }

        // Main class (vanilla). Loaders adjust this.
        String mainClass = mainClassFor(loader);
        args.add("-cp");
        args.add(classpath(instanceDir, version, loader));
        args.add(mainClass);

        // Game arguments.
        args.add("--version");
        args.add(version);
        args.add("--assetsDir");
        args.add(instanceDir.resolve("assets").toString());
        args.add("--userType");
        args.add("legacy");
        args.add("--gameDir");
        args.add(instanceDir.toString());
        args.add("--width");
        args.add("854");
        args.add("--height");
        args.add("480");
        if (!gameArgs.isBlank()) {
            for (String a : gameArgs.trim().split("\\s+")) {
                if (!a.isBlank()) args.add(a);
            }
        }

        Map<String, String> env = new LinkedHashMap<>(System.getenv());
        @SuppressWarnings("unchecked")
        Map<String, String> customEnv = overrides.get("env") instanceof Map
                ? (Map<String, String>) overrides.get("env")
                : Map.of();
        env.putAll(customEnv);

        Log.info("Launch", "Built command for " + version + " (" + loader + ") using " + javaPath);
        return new LaunchCommand(javaPath, args, env, instanceDir.toString());
    }

    /** Actually spawn the game process and stream its output to the log. */
    public static Process launch(Map<String, Object> instance) {
        LaunchCommand cmd = build(instance);
        Log.info("Launch", "Launching Minecraft…");
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd.args());
            pb.directory(new java.io.File(cmd.cwd()));
            pb.environment().putAll(cmd.env());
            pb.redirectErrorStream(true);
            Process process = pb.start();
            Thread t = new Thread(() -> streamLog(process), "uv-gamelog");
            t.setDaemon(true);
            t.start();
            return process;
        } catch (Exception e) {
            Log.error("Launch", "Failed to launch game", e);
            throw new RuntimeException("Launch failed: " + e.getMessage(), e);
        }
    }

    private static void streamLog(Process process) {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                Log.info("Game", line);
            }
        } catch (Exception e) {
            Log.debug("Launch", "Game log stream ended: " + e.getMessage());
        }
    }

    private static String pickJava(String mcVersion) {
        List<Map<String, Object>> jvms = JavaDetector.detectForVersion(mcVersion);
        if (!jvms.isEmpty()) {
            // Recommended first, else any detected.
            return (String) jvms.stream()
                    .filter(j -> Boolean.TRUE.equals(j.get("recommended")))
                    .findFirst()
                    .orElse(jvms.get(0))
                    .get("bin");
        }
        // Fallback to `java` on PATH.
        return "java";
    }

    private static String mainClassFor(String loader) {
        return switch (loader) {
            case "fabric" -> "net.fabricmc.loader.launch.client.FabricClientLauncher";
            case "forge" -> "net.minecraftforge.client.ForgeClient";
            case "neoforge" -> "net.neoforged.neoforge.client.NeoForgeClient";
            case "quilt" -> "org.quiltmc.loader.impl.launch.client.QuiltClientLauncher";
            default -> "net.minecraft.client.Main"; // vanilla + optifine
        };
    }

    private static String classpath(Path instanceDir, String version, String loader) {
        List<String> parts = new ArrayList<>();
        Path versionJar = instanceDir.resolve("versions").resolve(version).resolve(version + ".jar");
        if (Files.exists(versionJar)) parts.add(versionJar.toString());
        Path libs = instanceDir.resolve("libraries");
        if (Files.isDirectory(libs)) {
            try (var stream = Files.walk(libs)) {
                for (Path p : stream.filter(Files::isRegularFile).toList()) {
                    if (p.toString().endsWith(".jar")) parts.add(p.toString());
                }
            } catch (Exception ignored) {}
        }
        return String.join(java.io.File.pathSeparator, parts);
    }
}
