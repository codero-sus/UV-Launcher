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

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Thin wrapper around the JDK {@link HttpClient} with sensible launcher defaults. */
public final class Http {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private Http() {}

    /** GET a URL and return the response body as a string (null on failure). */
    public static String get(String url) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("User-Agent", "UV-Launcher/0.1.0")
                    .GET()
                    .build();
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                Log.warn("Http", "GET " + url + " → HTTP " + resp.statusCode());
                return null;
            }
            return resp.body();
        } catch (Exception e) {
            Log.debug("Http", "GET " + url + " failed: " + e.getMessage());
            return null;
        }
    }

    /** GET a URL and return the response body as bytes (null on failure). */
    public static byte[] getBytes(String url) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("User-Agent", "UV-Launcher/0.1.0")
                    .GET()
                    .build();
            HttpResponse<byte[]> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofByteArray());
            if (resp.statusCode() >= 400) {
                Log.warn("Http", "GET " + url + " → HTTP " + resp.statusCode());
                return null;
            }
            return resp.body();
        } catch (Exception e) {
            Log.debug("Http", "GET " + url + " failed: " + e.getMessage());
            return null;
        }
    }

    /** POST a JSON body and return the response body as a string (null on failure). */
    public static String postJson(String url, String jsonBody) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("User-Agent", "UV-Launcher/0.1.0")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                Log.warn("Http", "POST " + url + " → HTTP " + resp.statusCode() + ": " + resp.body());
                return null;
            }
            return resp.body();
        } catch (Exception e) {
            Log.debug("Http", "POST " + url + " failed: " + e.getMessage());
            return null;
        }
    }
}
