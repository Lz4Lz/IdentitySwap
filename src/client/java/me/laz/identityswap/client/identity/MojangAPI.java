package me.laz.identityswap.client.identity;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.laz.identityswap.client.IdentityswapClient;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Simple Mojang API wrapper:
 * resolve username -> UUID
 * fetch full profile (with skin textures and cape if present)
 */

public final class MojangAPI {
    private MojangAPI() {}

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static String fetchUuidForUsername(String username) {
        if (username == null || username.isEmpty() || username.length() > 16) {
            return null;
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.mojang.com/users/profiles/minecraft/" + username))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                return null;
            }

            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();

            return json.get("id").getAsString();

        } catch (IOException | InterruptedException e) {
            IdentityswapClient.LOGGER.error("Fetching UUID failed", e);
            return null;
        }
    }

    public static JsonObject fetchFullProfile(String UUID) {
        if (UUID == null || UUID.isEmpty()) return null;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + UUID))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) return null;

            return JsonParser.parseString(response.body()).getAsJsonObject();

        } catch (IOException | InterruptedException e) {
            IdentityswapClient.LOGGER.error("Fetching profile failed", e);
            return null;
        }
    }
}
