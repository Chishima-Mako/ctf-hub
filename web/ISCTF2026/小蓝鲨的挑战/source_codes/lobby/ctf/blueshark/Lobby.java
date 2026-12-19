/*
 * Decompiled with CFR 0.152.
 */
package ctf.blueshark;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public final class Lobby {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3L)).build();

    private Lobby() {
    }

    public static String base() {
        String configured = System.getenv("LOBBY");
        return configured == null || configured.isBlank() ? "http://127.0.0.1:8080" : configured;
    }

    public static String offer(String book, String text) {
        try {
            String body = "book=" + book + "&text=" + URLEncoder.encode(text, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder(URI.create(Lobby.base() + "/offer")).timeout(Duration.ofSeconds(5L)).header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build();
            return HTTP.send(request, HttpResponse.BodyHandlers.ofString()).body();
        }
        catch (Exception e) {
            return "the lobby did not answer: " + e.getClass().getSimpleName();
        }
    }

    public static boolean open() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(Lobby.base() + "/door")).timeout(Duration.ofSeconds(5L)).GET().build();
            return "open".equals(HTTP.send(request, HttpResponse.BodyHandlers.ofString()).body().trim());
        }
        catch (Exception e) {
            return false;
        }
    }
}

