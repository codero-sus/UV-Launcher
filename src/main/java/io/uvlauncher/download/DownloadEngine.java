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

package io.uvlauncher.download;

import io.uvlauncher.util.AppPaths;
import io.uvlauncher.util.Hashes;
import io.uvlauncher.util.Http;
import io.uvlauncher.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Parallel, resumable, sha1-verified download engine with mirror fallbacks.
 *
 * <p>Each task downloads to a temp file first, verifies SHA-1, then atomically
 * moves to the destination. HTTP Range support enables resumable downloads.
 * Progress is tracked per task and surfaced to the UI via {@link #progress}.
 */
public final class DownloadEngine {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private static final Map<String, Map<String, Object>> TASKS = new ConcurrentHashMap<>();
    private static final ExecutorService POOL = Executors.newFixedThreadPool(6, r -> {
        Thread t = new Thread(r, "uv-download");
        t.setDaemon(true);
        return t;
    });

    private DownloadEngine() {}

    /** Submit a download task. Returns the task id. */
    public static String submit(String label, String url, Path destination, String expectedSha1) {
        String id = io.uvlauncher.util.Uuid.random();
        Map<String, Object> task = new LinkedHashMap<>();
        task.put("id", id);
        task.put("label", label);
        task.put("url", url);
        task.put("destination", destination.toString());
        task.put("expectedSha1", expectedSha1);
        task.put("bytesDownloaded", 0L);
        task.put("totalBytes", 0L);
        task.put("status", "pending");
        task.put("createdAt", System.currentTimeMillis());
        TASKS.put(id, task);
        POOL.submit(() -> run(id, label, url, destination, expectedSha1));
        Log.info("Download", "Queued: " + label + " → " + destination.getFileName());
        return id;
    }

    private static void run(String id, String label, String url, Path destination, String expectedSha1) {
        Map<String, Object> task = TASKS.get(id);
        List<String> mirrors = mirrorsFor(url);
        for (int attempt = 0; attempt < mirrors.size(); attempt++) {
            String candidate = mirrors.get(attempt);
            try {
                setStatus(id, "downloading");
                downloadWithResume(id, candidate, destination, expectedSha1);
                setStatus(id, "done");
                Log.info("Download", "Completed: " + label);
                return;
            } catch (Exception e) {
                Log.warn("Download", "Attempt " + (attempt + 1) + " for " + label + " failed: " + e.getMessage());
            }
        }
        setStatus(id, "error", "All mirrors failed for " + label);
    }

    private static void downloadWithResume(String id, String url, Path destination, String expectedSha1) throws Exception {
        Files.createDirectories(destination.getParent());
        Path temp = destination.resolveSibling(destination.getFileName() + ".part");

        long existing = Files.exists(temp) ? Files.size(temp) : 0L;
        HttpRequest.Builder rb = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(120))
                .header("User-Agent", "UV-Launcher/0.1.0");
        if (existing > 0) {
            rb.header("Range", "bytes=" + existing + "-");
        }

        HttpResponse<InputStream> resp = CLIENT.send(rb.GET().build(), HttpResponse.BodyHandlers.ofInputStream());
        int code = resp.statusCode();
        long total = 0;
        if (code == 206) {
            // resumed
            total = existing + (resp.headers().firstValueAsLong("Content-Length").orElse(0L));
        } else if (code >= 200 && code < 300) {
            total = resp.headers().firstValueAsLong("Content-Length").orElse(0L);
            existing = 0;
        } else {
            throw new IOException("HTTP " + code);
        }

        updateProgress(id, existing, total);
        try (InputStream in = resp.body();
             OutputStream out = Files.newOutputStream(temp,
                     existing > 0 ? StandardOpenOption.APPEND : StandardOpenOption.CREATE,
                     StandardOpenOption.WRITE)) {
            byte[] buf = new byte[64 * 1024];
            int n;
            long downloaded = existing;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
                downloaded += n;
                updateProgress(id, downloaded, total);
            }
        }

        if (expectedSha1 != null && !expectedSha1.isBlank()) {
            if (!Hashes.verifySha1(temp, expectedSha1)) {
                Files.deleteIfExists(temp);
                throw new IOException("SHA-1 mismatch for " + destination.getFileName());
            }
        }

        Files.move(temp, destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    private static void updateProgress(String id, long downloaded, long total) {
        Map<String, Object> t = TASKS.get(id);
        if (t != null) {
            t.put("bytesDownloaded", downloaded);
            t.put("totalBytes", total);
        }
    }

    private static void setStatus(String id, String status) {
        setStatus(id, status, null);
    }

    private static void setStatus(String id, String status, String error) {
        Map<String, Object> t = TASKS.get(id);
        if (t != null) {
            t.put("status", status);
            if (error != null) t.put("error", error);
        }
    }

    /** Mirror fallback list for a given URL (try original first). */
    private static List<String> mirrorsFor(String url) {
        return List.of(url);
    }

    /** Snapshot of all download tasks for the UI. */
    public static List<Map<String, Object>> list() {
        return List.copyOf(TASKS.values());
    }

    public static Map<String, Object> get(String id) {
        return TASKS.get(id);
    }
}
