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
