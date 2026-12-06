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
