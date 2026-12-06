package io.uvlauncher.core;

import io.uvlauncher.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The log console: aggregates log entries, supports search, and runs a
 * crash-report analyzer that suggests concrete fixes.
 */
public final class LogService {

    private LogService() {}

    /** Snapshot of recent log entries, optionally filtered by a search string. */
    public static List<Map<String, Object>> entries(String search) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Log.Entry e : Log.recent()) {
            if (search != null && !search.isBlank()) {
                String hay = (e.level() + " " + e.source() + " " + e.message()).toLowerCase();
                if (!hay.contains(search.toLowerCase())) continue;
            }
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id", e.timestamp() + "-" + e.source());
            m.put("timestamp", e.timestamp());
            m.put("level", e.level().name().toLowerCase());
            m.put("source", e.source());
            m.put("message", e.message());
            out.add(m);
        }
        return out;
    }

    /**
     * Analyze a crash report / error log and suggest fixes. Looks for common
     * Minecraft crash signatures and returns actionable suggestions.
     */
    public static List<String> analyzeCrash(String report) {
        List<String> suggestions = new ArrayList<>();
        if (report == null) return suggestions;
        String r = report.toLowerCase();

        if (r.contains("outofmemoryerror") || r.contains("java heap space")) {
            suggestions.add("Increase the instance's memory allocation (Power-User → Memory slider) or close other apps.");
        }
        if (r.contains("unsatisfiedlinkerror") || r.contains("cannot load library")) {
            suggestions.add("Re-run the launcher's 'Repair instance' to re-extract native libraries for your OS.");
        }
        if (r.contains("classnotfoundexception") || r.contains("noclassdeffounderror")) {
            suggestions.add("A required library is missing — verify the loader version and reinstall the instance.");
        }
        if (r.contains("version mismatch") || r.contains("incompatible")) {
            suggestions.add("The mod/loader version is incompatible with this game version — update or downgrade it.");
        }
        if (r.contains("authentication failed") || r.contains("invalid session")) {
            suggestions.add("Re-login to your account, or switch to an offline account for single-player.");
        }
        if (r.contains("port already in use")) {
            suggestions.add("Stop the process using the port, or change the server/instance port.");
        }
        if (r.contains("java.lang.nosuchmethoderror")) {
            suggestions.add("A mod is out of date for this game version — update the mod or pick a compatible version.");
        }
        if (suggestions.isEmpty()) {
            suggestions.add("No common crash signature found. Check the full stack trace and search the log for 'ERROR'.");
        }
        return suggestions;
    }

    /** Convenience: analyze the most recent ERROR entries. */
    public static List<String> analyzeRecent() {
        StringBuilder sb = new StringBuilder();
        for (Log.Entry e : Log.recent()) {
            if (e.level() == Log.Level.ERROR) sb.append(e.message()).append('\n');
        }
        return analyzeCrash(sb.toString());
    }

    /** Quick level-regex helper for the UI (unused but available for filters). */
    public static boolean matchesLevel(String level, String regex) {
        return level != null && Pattern.compile(regex).matcher(level).find();
    }
}
