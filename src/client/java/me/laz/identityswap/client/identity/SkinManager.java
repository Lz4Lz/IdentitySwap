package me.laz.identityswap.client.identity;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.laz.identityswap.client.IdentityswapClient;
import me.laz.identityswap.client.mixin.PlayerSkinTextureDownloaderAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/*
* SkinManager - Fetches skin from MojangAPI:
* Handles downloading, decoding, and applying custom player textures
* */

public class SkinManager {

    private SkinManager() {}
    private static final AtomicReference<SkinTextures> cachedSkinTextures = new AtomicReference<>(null);

    public static SkinTextures getSkinTextures() {
        SkinTextures textures = cachedSkinTextures.get();
        if (textures != null) return textures;
        return getFallbackSkin();
    }

    public static void clearCache() {
        cachedSkinTextures.set(null);
    }

    public static void fetchSkinAsync(String username) {
        new Thread(() -> {
            try {
                String uuid = MojangAPI.fetchUuidForUsername(username);
                if (uuid == null) return;

                JsonObject profile = MojangAPI.fetchFullProfile(uuid);
                if (profile == null || !profile.has("properties")) return;

                String base64 = extractTexturesProperty(profile);
                if (base64 == null) return;

                String decoded = new String(
                        Base64.getDecoder().decode(base64),
                        StandardCharsets.UTF_8
                );

                JsonObject texturesJson =
                        JsonParser.parseString(decoded).getAsJsonObject();

                TextureData data = extractTextureData(texturesJson);
                if (data == null) return;

                NativeImage skinImage = downloadImage(data.skinUrl);
                NativeImage capeImage =
                        data.capeUrl != null ? downloadImage(data.capeUrl) : null;

                MinecraftClient client = MinecraftClient.getInstance();
                if (client == null) return;

                applyTextures(client, username, skinImage, capeImage, data);
                IdentityswapClient.LOGGER.info("Applied skin: {}", username);

            } catch (Throwable t) {
                IdentityswapClient.LOGGER.error("Failed applying skin ", t);
            }
        }, "IdentitySkinFetcher").start();
    }

    private static SkinTextures getFallbackSkin() {
        String fakeName = IdentityManager.getName();
        if(fakeName == null) return null;
        UUID fallbackUuid = UUID.nameUUIDFromBytes(fakeName.getBytes());
        return net.minecraft.client.util.DefaultSkinHelper.getSkinTextures(fallbackUuid);
    }

    private static NativeImage convertLegacySkinIfNeeded(NativeImage image, String url) {
        if (image == null) return null;

        if (image.getHeight() == 32) {
            return PlayerSkinTextureDownloaderAccessor
                    .identityswap$remapTexture(image, url);
        }
        return image;
    }

    private static TextureData extractTextureData(JsonObject texturesJson) {
        JsonObject texturesRoot = texturesJson.getAsJsonObject("textures");
        if (texturesRoot == null || !texturesRoot.has("SKIN")) return null;

        JsonObject skinObj = texturesRoot.getAsJsonObject("SKIN");
        String skinUrl = skinObj.get("url").getAsString();

        String capeUrl = texturesRoot.has("CAPE")
                ? texturesRoot.getAsJsonObject("CAPE").get("url").getAsString()
                : null;

        PlayerSkinType model = PlayerSkinType.WIDE;
        if (skinObj.has("metadata")) {
            JsonObject metadata = skinObj.getAsJsonObject("metadata");
            if (metadata.has("model")
                    && "slim".equalsIgnoreCase(metadata.get("model").getAsString())) {
                model = PlayerSkinType.SLIM;
            }
        }

        return new TextureData(skinUrl, capeUrl, model);
    }

    private static NativeImage downloadImage(String url) throws Exception {
        try (InputStream stream = new URL(url).openStream()) {
            return NativeImage.read(stream);
        }
    }

    private static void applyTextures(
            MinecraftClient client,
            String username,
            NativeImage skinImage,
            NativeImage capeImage,
            TextureData data
    ) {
        client.execute(() -> {
            try {
                Identifier skinId = Identifier.of(
                        "identityswap",
                        "fake_skin_" + username.toLowerCase(Locale.ROOT)
                );

                NativeImage finalSkin = convertLegacySkinIfNeeded(skinImage, data.skinUrl);

                client.getTextureManager().registerTexture(
                        skinId,
                        new NativeImageBackedTexture(
                                () -> "identityswap_skin_" + username,
                                finalSkin
                        )
                );

                AssetInfo.TextureAsset skinAsset = new AssetInfo.SkinAssetInfo(skinId, data.skinUrl);
                AssetInfo.TextureAsset capeAsset = null;

                if (capeImage != null) {
                    Identifier capeId = Identifier.of(
                            "identityswap",
                            "fake_cape_" + username.toLowerCase(Locale.ROOT)
                    );

                    client.getTextureManager().registerTexture(
                            capeId,
                            new NativeImageBackedTexture(
                                    () -> "identityswap_cape_" + username,
                                    capeImage
                            )
                    );
                    capeAsset = new AssetInfo.SkinAssetInfo(capeId, data.capeUrl);
                }

                SkinTextures textures = new SkinTextures(
                        skinAsset,
                        capeAsset,
                        null,
                        data.model,
                        false
                );
                cachedSkinTextures.set(textures);

            } catch(Throwable t) {
                IdentityswapClient.LOGGER.error("Failed applying textures for {}", username, t);
            }
        });
    }
    private static String extractTexturesProperty(JsonObject profileJson) {
        if (!profileJson.has("properties")) return null;

        var props = profileJson.getAsJsonArray("properties");

        for (var elem : props) {
            var obj = elem.getAsJsonObject();
            if ("textures".equals(obj.get("name").getAsString())) {
                return obj.get("value").getAsString();
            }
        }

        return null;
    }

    private record TextureData(String skinUrl, String capeUrl, PlayerSkinType model) {}
}
