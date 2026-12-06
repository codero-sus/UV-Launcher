package io.uvlauncher.util;

import java.time.Instant;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

/**
 * Lightweight leveled logger. Emits to stdout and (optionally) keeps a ring of
 * recent entries so the UI "log console" can render colored, searchable output.
 */
public final class Log {

    public enum Level { DEBUG, INFO, WARN, ERROR }

    public record Entry(long timestamp, Level level, String source, String message) {}

    private static final List<Entry> RING = new CopyOnWriteArrayList<>();
    private static final int RING_SIZE = 2000;
    private static boolean debugEnabled = "true".equalsIgnoreCase(System.getenv("UV_DEBUG"));

    private Log() {}

    private static void emit(Level level, String source, String message) {
        Entry e = new Entry(Instant.now().toEpochMilli(), level, source, message);
        RING.add(e);
        while (RING.size() > RING_SIZE) RING.remove(0);
        String color = switch (level) {
            case DEBUG -> "\033[2m";
            case INFO -> "\033[36m";
            case WARN -> "\033[33m";
            case ERROR -> "\033[31m";
        };
        String reset = "\033[0m";
        System.out.printf("%s[%s] %s%s%s%s%n",
                color, level, source, color, ": ", reset + message);
    }

    public static void debug(String source, String msg) {
        if (debugEnabled) emit(Level.DEBUG, source, msg);
    }

    public static void info(String source, String msg) { emit(Level.INFO, source, msg); }

    public static void warn(String source, String msg) { emit(Level.WARN, source, msg); }

    public static void error(String source, String msg) { emit(Level.ERROR, source, msg); }

    public static void error(String source, String msg, Throwable t) {
        emit(Level.ERROR, source, msg + " (" + t.getMessage() + ")");
    }

    /** Snapshot of the recent log ring, newest last. */
    public static List<Entry> recent() {
        return List.copyOf(RING);
    }

    public static void clear() { RING.clear(); }
}
