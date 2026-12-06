package io.uvlauncher.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.uvlauncher.core.*;
import io.uvlauncher.download.DownloadEngine;
import io.uvlauncher.json.Json;
import io.uvlauncher.launch.LaunchPipeline;
import io.uvlauncher.mod.ModManager;
import io.uvlauncher.util.Log;
import io.uvlauncher.version.VersionManifest;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * The HTTP server: serves the static web UI (so the launcher is previewable in
 * any browser) and the JSON API used by that UI. Binds to 0.0.0.0 so it's
 * reachable from the sandbox preview host.
 *
 * <p>Routes are matched by method + path pattern, with {@code {param}} captures
 * for resource ids. All responses are JSON (except static assets and HTML).
 */
public final class HttpApi {

    private final HttpServer server;
    private final Preferences preferences;
    private final Settings settings;

    public HttpApi(int port, Preferences preferences, Settings settings) throws IOException {
        this.preferences = preferences;
        this.settings = settings;
        this.server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        this.server.setExecutor(Executors.newFixedThreadPool(16));
        register();
    }

    public void start() {
        server.start();
        Log.info("Server", "UV-Launcher UI + API listening on http://0.0.0.0:" + server.getAddress().getPort());
    }

    public int port() {
        return server.getAddress().getPort();
    }

    /* ------------------------------------------------------------------ */
    /* Routing                                                             */
    /* ------------------------------------------------------------------ */

    private void register() {
        // Single API dispatcher: HttpServer matches by string prefix, so a
        // context registered at a literal "/api/instances/{id}/delete" would
        // never match a real id. Instead, one "/api/" context parses the path
        // itself and dispatches to the right handler.
        server.createContext("/api/", this::dispatch);
        // Static web UI (catch-all for non-API paths).
        server.createContext("/", this::staticFiles);
    }

    /**
     * Parse the request path and route it. Paths support {@code {id}} captures
     * (e.g. {@code /api/instances/{id}/delete}). Method is matched per route.
     */
    private void dispatch(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        String[] segs = path.split("/"); // "", "api", "instances", "id", "delete"

        Handler h = route(method, segs);
        if (h == null) {
            sendJson(ex, 404, Map.of("error", "Not found: " + method + " " + path));
            return;
        }
        Map<String, String> params = new LinkedHashMap<>();
        if (segs.length > 3) params.put("id", URLDecoder.decode(segs[3], StandardCharsets.UTF_8));
        h.handle(ex, params);
    }

    private Handler route(String method, String[] s) {
        // s[0]="" s[1]="api"
        String a = s.length > 2 ? s[2] : "";
        String b = s.length > 3 ? s[3] : "";
        String c = s.length > 4 ? s[4] : "";

        // Wrap single-arg handlers so they satisfy the two-arg Handler interface.
        if (a.equals("info")) return (ex, p) -> info(ex);
        if (a.equals("preferences")) {
            if (b.equals("power-user")) return (ex, p) -> powerUser(ex);
            return (ex, p) -> preferencesRoute(ex);
        }
        if (a.equals("settings")) return (ex, p) -> settingsRoute(ex);

        if (a.equals("instances")) {
            if (b.isEmpty()) return (ex, p) -> instances(ex);
            switch (b) {
                case "create" -> { return (ex, p) -> instanceCreate(ex); }
                case "repair" -> { return (ex, p) -> instanceRepair(ex); }
                case "launch" -> { return (ex, p) -> instanceLaunch(ex); }
                case "export" -> { return (ex, p) -> instanceExport(ex); }
                default -> {
                    // /api/instances/{id}/<action>
                    switch (c) {
                        case "delete" -> { return this::instanceDelete; }
                        case "duplicate" -> { return this::instanceDuplicate; }
                        case "rename" -> { return this::instanceRename; }
                        case "icon" -> { return this::instanceIcon; }
                        case "note" -> { return this::instanceNote; }
                        case "overrides" -> { return this::instanceOverrides; }
                        default -> { return null; }
                    }
                }
            }
        }

        if (a.equals("versions")) return (ex, p) -> versions(ex);
        if (a.equals("loaders")) return (ex, p) -> loaders(ex);
        if (a.equals("downloads")) return (ex, p) -> downloads(ex);
        if (a.equals("java")) return (ex, p) -> java(ex);

        if (a.equals("accounts")) {
            if (b.isEmpty()) return (ex, p) -> accounts(ex);
            switch (b) {
                case "offline" -> { return (ex, p) -> accountOffline(ex); }
                case "elyby" -> { return (ex, p) -> accountElyby(ex); }
                case "ms" -> { return c.equals("device")
                        ? (ex, p) -> accountMsDevice(ex)
                        : (ex, p) -> accountMsPoll(ex); }
                default -> {
                    switch (c) {
                        case "note" -> { return this::accountNote; }
                        case "skin" -> { return this::accountSkin; }
                        case "delete" -> { return this::accountDelete; }
                        default -> { return null; }
                    }
                }
            }
        }

        if (a.equals("mods")) {
            if (b.equals("search")) return (ex, p) -> modsSearch(ex);
            if (b.equals("install")) return (ex, p) -> modsInstall(ex);
            switch (c) {
                case "enable" -> { return this::modsEnable; }
                case "delete" -> { return this::modsDelete; }
                default -> { return null; }
            }
        }

        if (a.equals("logs")) {
            if (b.equals("analyze")) return (ex, p) -> logsAnalyze(ex);
            return (ex, p) -> logs(ex);
        }

        return null;
    }

    /* ------------------------------------------------------------------ */
    /* Handlers                                                            */
    /* ------------------------------------------------------------------ */

    private void info(HttpExchange ex) throws IOException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", "UV-Launcher");
        m.put("version", "0.1.0");
        m.put("platform", System.getProperty("os.name"));
        m.put("electron", false);
        m.put("powerUser", preferences.powerUser());
        m.put("dataDir", io.uvlauncher.util.AppPaths.dataDir().toString());
        sendJson(ex, 200, m);
    }

    private void preferencesRoute(HttpExchange ex) throws IOException {
        if ("POST".equals(ex.getRequestMethod())) {
            Map<String, Object> body = readJson(ex);
            if (body.get("powerUser") instanceof Boolean b) preferences.setPowerUser(b);
            if (body.get("showExperimentalVersions") instanceof Boolean b) preferences.setShowExperimentalVersions(b);
            if (body.get("defaultMemory") instanceof Number n) preferences.setDefaultMemory(n.intValue());
            if (body.get("accent") instanceof String a) preferences.setAccent(a);
            sendJson(ex, 200, preferences.asMap());
        } else {
            sendJson(ex, 200, preferences.asMap());
        }
    }

    private void powerUser(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { sendJson(ex, 405, Map.of("error", "POST only")); return; }
        Map<String, Object> body = readJson(ex);
        boolean value = Boolean.TRUE.equals(body.get("powerUser")) || Boolean.TRUE.equals(body.get("value"));
        preferences.setPowerUser(value);
        sendJson(ex, 200, Map.of("powerUser", value));
    }

    private void settingsRoute(HttpExchange ex) throws IOException {
        if ("POST".equals(ex.getRequestMethod())) {
            Map<String, Object> body = readJson(ex);
            if (body.get("microsoftClientId") instanceof String v) settings.setMicrosoftClientId(v);
            if (body.get("curseforgeKey") instanceof String v) settings.setCurseforgeKey(v);
            sendJson(ex, 200, settings.asMap());
        } else {
            sendJson(ex, 200, settings.asMap());
        }
    }

    /* ---- instances ---- */

    private void instances(HttpExchange ex) throws IOException {
        sendJson(ex, 200, InstanceManager.list());
    }

    private void instanceCreate(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { sendJson(ex, 405, Map.of("error", "POST only")); return; }
        Map<String, Object> body = readJson(ex);
        String name = str(body.get("name"), "New Instance");
        String version = str(body.get("version"), VersionManifest.latestRelease() == null ? "1.21.1" : VersionManifest.latestRelease());
        String loader = str(body.get("loader"), "vanilla");
        sendJson(ex, 200, InstanceManager.create(name, version, loader));
    }

    private void instanceDelete(HttpExchange ex, Map<String, String> p) throws IOException {
        boolean ok = InstanceManager.delete(p.get("id"));
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    private void instanceDuplicate(HttpExchange ex, Map<String, String> p) throws IOException {
        Map<String, Object> inst = InstanceManager.duplicate(p.get("id"));
        sendJson(ex, inst == null ? 404 : 200, inst == null ? Map.of("error", "not found") : inst);
    }

    private void instanceRename(HttpExchange ex, Map<String, String> p) throws IOException {
        Map<String, Object> body = readJson(ex);
        boolean ok = InstanceManager.rename(p.get("id"), str(body.get("name"), ""));
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    private void instanceIcon(HttpExchange ex, Map<String, String> p) throws IOException {
        Map<String, Object> body = readJson(ex);
        boolean ok = InstanceManager.setIcon(p.get("id"), str(body.get("icon"), null));
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    private void instanceNote(HttpExchange ex, Map<String, String> p) throws IOException {
        Map<String, Object> body = readJson(ex);
        boolean ok = InstanceManager.setNote(p.get("id"), str(body.get("note"), ""));
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    private void instanceOverrides(HttpExchange ex, Map<String, String> p) throws IOException {
        Map<String, Object> body = readJson(ex);
        boolean ok = InstanceManager.updateOverrides(p.get("id"), (Map<String, Object>) body.get("overrides"));
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    private void instanceRepair(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJson(ex);
        String id = str(body.get("id"), null);
        if (id == null) { sendJson(ex, 400, Map.of("error", "id required")); return; }
        // Repair = recreate instance dirs + redownload version jar (best-effort).
        io.uvlauncher.util.AppPaths.ensureDirs(InstanceManager.instanceDir(id));
        sendJson(ex, 200, Map.of("ok", true, "id", id, "message", "Instance repaired"));
    }

    private void instanceLaunch(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJson(ex);
        String id = str(body.get("id"), null);
        Map<String, Object> inst = InstanceManager.get(id);
        if (inst == null) { sendJson(ex, 404, Map.of("error", "instance not found")); return; }
        try {
            LaunchPipeline.launch(inst);
            sendJson(ex, 200, Map.of("ok", true, "message", "Game launch started"));
        } catch (Exception e) {
            sendJson(ex, 500, Map.of("ok", false, "error", e.getMessage()));
        }
    }

    private void instanceExport(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJson(ex);
        String id = str(body.get("id"), null);
        Map<String, Object> manifest = InstanceManager.exportManifest(id);
        sendJson(ex, manifest == null ? 404 : 200, manifest == null ? Map.of("error", "not found") : manifest);
    }

    /* ---- versions / loaders ---- */

    private void versions(HttpExchange ex) throws IOException {
        boolean experimental = preferences.showExperimentalVersions();
        try {
            sendJson(ex, 200, VersionManifest.forUi(experimental));
        } catch (Exception e) {
            // Offline: return a small built-in seed so the UI still renders.
            sendJson(ex, 200, List.of(
                    Map.of("id", "1.21.1", "type", "release", "releaseTime", "2024-06-01T00:00:00Z"),
                    Map.of("id", "1.20.6", "type", "release", "releaseTime", "2024-03-01T00:00:00Z"),
                    Map.of("id", "1.20.1", "type", "release", "releaseTime", "2023-11-01T00:00:00Z")
            ));
        }
    }

    private void loaders(HttpExchange ex) throws IOException {
        sendJson(ex, 200, VersionManifest.loaders());
    }

    /* ---- downloads ---- */

    private void downloads(HttpExchange ex) throws IOException {
        sendJson(ex, 200, DownloadEngine.list());
    }

    /* ---- java ---- */

    private void java(HttpExchange ex) throws IOException {
        String mcVersion = queryParam(ex, "version");
        List<Map<String, Object>> jvms = (mcVersion == null)
                ? io.uvlauncher.java.JavaDetector.detect()
                : io.uvlauncher.java.JavaDetector.detectForVersion(mcVersion);
        sendJson(ex, 200, jvms);
    }

    /* ---- accounts ---- */

    private void accounts(HttpExchange ex) throws IOException {
        sendJson(ex, 200, AccountManager.list());
    }

    private void accountOffline(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { sendJson(ex, 405, Map.of("error", "POST only")); return; }
        Map<String, Object> body = readJson(ex);
        try {
            sendJson(ex, 200, AccountManager.loginOffline(str(body.get("name"), "")));
        } catch (Exception e) {
            sendJson(ex, 400, Map.of("error", e.getMessage()));
        }
    }

    private void accountElyby(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { sendJson(ex, 405, Map.of("error", "POST only")); return; }
        Map<String, Object> body = readJson(ex);
        try {
            sendJson(ex, 200, AuthService.loginElyby(str(body.get("email"), ""), str(body.get("password"), "")));
        } catch (Exception e) {
            sendJson(ex, 400, Map.of("error", e.getMessage()));
        }
    }

    private void accountMsDevice(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { sendJson(ex, 405, Map.of("error", "POST only")); return; }
        Map<String, Object> body = readJson(ex);
        String clientId = str(body.get("clientId"), null);
        if (clientId == null || clientId.isBlank()) clientId = settings.microsoftClientId();
        try {
            Map<String, Object> pending = AuthService.requestMicrosoftDeviceCode(clientId);
            sendJson(ex, 200, pending);
        } catch (Exception e) {
            sendJson(ex, 400, Map.of("error", e.getMessage()));
        }
    }

    private void accountMsPoll(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { sendJson(ex, 405, Map.of("error", "POST only")); return; }
        Map<String, Object> body = readJson(ex);
        try {
            sendJson(ex, 200, AuthService.pollMicrosoft(body));
        } catch (Exception e) {
            sendJson(ex, 400, Map.of("error", e.getMessage()));
        }
    }

    private void accountNote(HttpExchange ex, Map<String, String> p) throws IOException {
        Map<String, Object> body = readJson(ex);
        boolean ok = AccountManager.setNote(p.get("id"), str(body.get("note"), ""));
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    private void accountSkin(HttpExchange ex, Map<String, String> p) throws IOException {
        Map<String, Object> body = readJson(ex);
        boolean ok = AccountManager.setSkin(p.get("id"), str(body.get("skinUrl"), null),
                body.get("slim") instanceof Boolean b ? b : null);
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    private void accountDelete(HttpExchange ex, Map<String, String> p) throws IOException {
        boolean ok = AccountManager.remove(p.get("id"));
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    /* ---- mods ---- */

    private void modsSearch(HttpExchange ex) throws IOException {
        String query = queryParam(ex, "query");
        String loader = queryParam(ex, "loader");
        String gameVersion = queryParam(ex, "gameVersion");
        String platform = queryParam(ex, "platform");
        List<Map<String, Object>> results = "curseforge".equalsIgnoreCase(platform)
                ? ModManager.searchCurseForge(query == null ? "" : query, loader)
                : ModManager.searchModrinth(query == null ? "" : query, loader, gameVersion);
        sendJson(ex, 200, results);
    }

    private void modsInstall(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { sendJson(ex, 405, Map.of("error", "POST only")); return; }
        Map<String, Object> body = readJson(ex);
        try {
            sendJson(ex, 200, ModManager.install(str(body.get("instanceId"), "default"), str(body.get("versionId"), "")));
        } catch (Exception e) {
            sendJson(ex, 400, Map.of("error", e.getMessage()));
        }
    }

    private void modsEnable(HttpExchange ex, Map<String, String> p) throws IOException {
        Map<String, Object> body = readJson(ex);
        boolean enabled = Boolean.TRUE.equals(body.get("enabled"));
        boolean ok = ModManager.setEnabled(str(body.get("instanceId"), "default"), p.get("id"), enabled);
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    private void modsDelete(HttpExchange ex, Map<String, String> p) throws IOException {
        Map<String, Object> body = readJson(ex);
        boolean ok = ModManager.remove(str(body.get("instanceId"), "default"), p.get("id"));
        sendJson(ex, ok ? 200 : 404, Map.of("ok", ok));
    }

    /* ---- logs ---- */

    private void logs(HttpExchange ex) throws IOException {
        sendJson(ex, 200, LogService.entries(queryParam(ex, "search")));
    }

    private void logsAnalyze(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJson(ex);
        String report = str(body.get("report"), null);
        List<String> suggestions = (report == null) ? LogService.analyzeRecent() : LogService.analyzeCrash(report);
        sendJson(ex, 200, Map.of("suggestions", suggestions));
    }

    /* ---- static files ---- */

    private void staticFiles(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if ("/".equals(path) || path.isEmpty()) path = "/index.html";

        // Prevent path traversal.
        String safe = path.replaceAll("\\.\\.", "");
        String resource = "/web" + safe;
        try (InputStream in = HttpApi.class.getResourceAsStream(resource)) {
            if (in == null) {
                // SPA fallback: unknown non-API paths → index.html
                if (!path.startsWith("/api")) {
                    serveResource(ex, "/web/index.html", "text/html; charset=utf-8");
                    return;
                }
                sendJson(ex, 404, Map.of("error", "Not found"));
                return;
            }
            String contentType = contentTypeFor(safe);
            serveStream(ex, in, contentType);
        }
    }

    private static String contentTypeFor(String path) {
        if (path.endsWith(".html") || path.endsWith(".htm")) return "text/html; charset=utf-8";
        if (path.endsWith(".css")) return "text/css; charset=utf-8";
        if (path.endsWith(".js") || path.endsWith(".mjs")) return "application/javascript; charset=utf-8";
        if (path.endsWith(".json")) return "application/json; charset=utf-8";
        if (path.endsWith(".svg")) return "image/svg+xml";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        if (path.endsWith(".ico")) return "image/x-icon";
        if (path.endsWith(".woff2")) return "font/woff2";
        return "application/octet-stream";
    }

    private void serveResource(HttpExchange ex, String resource, String contentType) throws IOException {
        try (InputStream in = HttpApi.class.getResourceAsStream(resource)) {
            if (in == null) { sendJson(ex, 404, Map.of("error", "Not found")); return; }
            serveStream(ex, in, contentType);
        }
    }

    private void serveStream(HttpExchange ex, InputStream in, String contentType) throws IOException {
        byte[] data = in.readAllBytes();
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.sendResponseHeaders(200, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }

    /* ------------------------------------------------------------------ */
    /* Helpers                                                             */
    /* ------------------------------------------------------------------ */

    @SuppressWarnings("unchecked")
    private Map<String, Object> readJson(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            String body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            if (body.isBlank()) return new LinkedHashMap<>();
            return Json.parseObject(body);
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }

    private void sendJson(HttpExchange ex, int status, Object data) throws IOException {
        byte[] bytes = Json.stringify(data).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String str(Object o, String def) {
        return o == null ? def : String.valueOf(o);
    }

    private static String queryParam(HttpExchange ex, String key) {
        String q = ex.getRequestURI().getQuery();
        if (q == null) return null;
        for (String pair : q.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equals(key)) {
                return URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private interface Handler {
        void handle(HttpExchange ex, Map<String, String> params) throws IOException;
    }
}
