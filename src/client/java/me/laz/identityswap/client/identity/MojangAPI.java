package me.laz.identityswap.client.identity;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.laz.identityswap.client.IdentityswapClient;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Simple Mojang API wrapper:
 * resolve username -> UUID
 * fetch full profile (with skin textures and capes if present)
 */

public final class MojangAPI {
    private MojangAPI() {}

    public static String fetchUuidForUsername(String username) {
        if (username == null || username.isEmpty()) return null;

        try {
            URL url = new URL("https://api.mojang.com/users/profiles/minecraft/" + username);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() != 200) return null;

            JsonObject json = JsonParser.parseReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
            ).getAsJsonObject();

            //IdentityswapClient.LOGGER.info("Fetched UUID: {}", json.get("id").getAsString());

            return json.get("id").getAsString();
        } catch (Throwable t) {
            IdentityswapClient.LOGGER.error("fetching UUID failed", t);
            return null;
        }
    }

    public static JsonObject fetchFullProfile(String UUID) {
        if (UUID == null || UUID.isEmpty()) return null;

        try {
            URL url = new URL("https://sessionserver.mojang.com/session/minecraft/profile/" + UUID + "?unsigned=false");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() != 200) return null;

            try (InputStreamReader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();
                //IdentityswapClient.LOGGER.info("Fetched profile JSON: {}", obj);
                return obj;
            }
        } catch (Throwable t) {
            IdentityswapClient.LOGGER.error("fetching profile failed", t);
            return null;
        }
    }
}
