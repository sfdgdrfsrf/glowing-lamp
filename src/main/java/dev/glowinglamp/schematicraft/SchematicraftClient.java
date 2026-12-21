package dev.glowinglamp.schematicraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.glowinglamp.LampConfig;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Small, dependency-free Schematicraft transport.
 *
 * DTOs intentionally remain caller-supplied until the live OpenAPI request/response
 * schemas are bound. This class never follows API-provided URLs and never logs secrets.
 */
public final class SchematicraftClient {
    public static final URI API_ROOT = URI.create("https://schematicraft.com/api/ingame/v1/");
    private static final int MAX_JSON_BYTES = 2 * 1024 * 1024;
    private static final int MAX_DOWNLOAD_BYTES = 32 * 1024 * 1024;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    private String apiKey() {
        String key = LampConfig.SCHEMATICRAFT_KEY.get().trim();
        if (key.isEmpty()) throw new IllegalStateException("Set the Schematicraft API key in config/glowing_lamp-common.toml");
        if (!(key.startsWith("sk_live_") || key.startsWith("sk_test_"))) {
            throw new IllegalStateException("Schematicraft key must start with sk_live_ or sk_test_");
        }
        return key;
    }

    public CompletableFuture<JsonObject> aiSearch(JsonObject requestBody) {
        return jsonRequest("search/ai", "POST", requestBody, null);
    }

    public CompletableFuture<JsonObject> search(String encodedQuery) {
        String query = java.net.URLEncoder.encode(encodedQuery, java.nio.charset.StandardCharsets.UTF_8);
        return jsonRequest("search?q=" + query, "GET", null, null);
    }

    public CompletableFuture<byte[]> download(String schematicId) {
        if (schematicId == null || !schematicId.matches("[A-Za-z0-9_-]{1,100}")) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Invalid schematic ID"));
        }
        HttpRequest request = HttpRequest.newBuilder(API_ROOT.resolve("schematics/" + schematicId + "/download"))
                .timeout(Duration.ofSeconds(45))
                .header("Authorization", "Bearer " + apiKey())
                .header("Accept", "application/octet-stream, application/json")
                .header("X-Request-Id", UUID.randomUUID().toString())
                .GET().build();

        return http.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray()).thenApply(response -> {
            byte[] bytes = response.body();
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Schematicraft download failed (HTTP " + response.statusCode() + ")");
            }
            if (bytes.length == 0 || bytes.length > MAX_DOWNLOAD_BYTES) {
                throw new IllegalStateException("Schematicraft download was empty or exceeded 32 MiB");
            }
            return bytes;
        });
    }

    private CompletableFuture<JsonObject> jsonRequest(String path, String method, JsonObject body, String requestId) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(API_ROOT.resolve(path))
                .timeout(Duration.ofSeconds(25))
                .header("Authorization", "Bearer " + apiKey())
                .header("Accept", "application/json");
        if ("POST".equals(method)) {
            builder.header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body == null ? "{}" : body.toString()));
        } else {
            builder.GET();
        }
        if (requestId != null) builder.header("X-Request-Id", requestId);

        return http.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofByteArray()).thenApply(response -> {
            byte[] bytes = response.body();
            if (bytes.length > MAX_JSON_BYTES) throw new IllegalStateException("Schematicraft response exceeded 2 MiB");
            String text = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Schematicraft request failed (HTTP " + response.statusCode() + "): " + safeError(text));
            }
            try {
                return JsonParser.parseString(text).getAsJsonObject();
            } catch (RuntimeException ex) {
                throw new IllegalStateException("Schematicraft returned invalid JSON", ex);
            }
        });
    }

    private static String safeError(String body) {
        try {
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            String message = json.has("message") ? json.get("message").getAsString() : "No error details";
            return message.length() > 240 ? message.substring(0, 240) : message;
        } catch (RuntimeException ignored) {
            return "No error details";
        }
    }
}
