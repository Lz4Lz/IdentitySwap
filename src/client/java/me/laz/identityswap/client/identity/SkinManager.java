package me.laz.identityswap.client.identity;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import me.laz.identityswap.client.IdentityswapClient;
import me.laz.identityswap.client.mixin.SkinTextureDownloaderInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class SkinManager {
    private SkinManager() {}

    private static final AtomicReference<PlayerSkin> currentSkin = new AtomicReference<>();
    private static final AtomicReference<Identifier> currentSkinId = new AtomicReference<>();
    private static final AtomicReference<Identifier> currentCapeId = new AtomicReference<>();

    // Very hacky race-condition fix.
    private static final AtomicBoolean fetching = new AtomicBoolean(false);

    public static PlayerSkin getSkinTextures() {
        PlayerSkin skin = currentSkin.get();
        return skin != null ? skin : getFallbackSkin();
    }

    public static void clear() {
        Identifier skinId = currentSkinId.getAndSet(null);
        Identifier capeId = currentCapeId.getAndSet(null);
        currentSkin.set(null);

        Minecraft.getInstance().execute(() -> {
            if (skinId != null) Minecraft.getInstance().getTextureManager().release(skinId);
            if (capeId != null) Minecraft.getInstance().getTextureManager().release(capeId);
        });
    }

    public static boolean fetchSkinAsync(String username) {

        if (!fetching.compareAndSet(false, true)) {
            return true; // Already running
        }

        new Thread(() -> {
            try {
                String uuid = MojangAPI.fetchUuidForUsername(username);
                if (uuid == null) return;

                JsonObject profile = MojangAPI.fetchFullProfile(uuid);
                if (profile == null) return;

                String base64 = extractTexturesProperty(profile);
                if (base64 == null) return;

                String decoded = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
                TextureData data = extractTextureData(JsonParser.parseString(decoded).getAsJsonObject());
                if (data == null) return;

                NativeImage skinImage = downloadImage(data.skinUrl);
                NativeImage capeImage = data.capeUrl != null ? downloadImage(data.capeUrl) : null;

                applyTextures(username, skinImage, capeImage, data);
                IdentityswapClient.LOGGER.info("Applied skin: {}", username);
            } catch (Throwable t) {
                IdentityswapClient.LOGGER.error("Failed applying skin", t);
            } finally {
                fetching.set(false);
            }
        }, "IdentitySkinFetcher").start();

        return false; // started
    }


    private static PlayerSkin getFallbackSkin() {
        String name = IdentityManager.getName();
        if (name == null) return null;
        UUID uuid = UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
        return net.minecraft.client.resources.DefaultPlayerSkin.get(uuid);
    }

    private static NativeImage convertLegacySkinIfNeeded(NativeImage image, String url) {
        if (image == null || image.getHeight() != 32) return image;

        NativeImage processed = SkinTextureDownloaderInvoker.identityswap$processLegacySkin(image, url);
        SkinTextureDownloaderInvoker.identityswap$doNotchTransparencyHack(processed, 32, 0, 64, 32);
        SkinTextureDownloaderInvoker.identityswap$setNoAlpha(processed, 0, 16, 64, 32);
        return processed;
    }

    private static TextureData extractTextureData(JsonObject texturesJson) {
        JsonObject textures = texturesJson.getAsJsonObject("textures");
        if (textures == null || !textures.has("SKIN")) return null;

        JsonObject skinObj = textures.getAsJsonObject("SKIN");
        String skinUrl = skinObj.get("url").getAsString();
        String capeUrl = textures.has("CAPE")
                ? textures.getAsJsonObject("CAPE").get("url").getAsString()
                : null;

        PlayerModelType model = PlayerModelType.WIDE;
        if (skinObj.has("metadata")) {
            JsonObject meta = skinObj.getAsJsonObject("metadata");
            if (meta.has("model") && "slim".equalsIgnoreCase(meta.get("model").getAsString())) {
                model = PlayerModelType.SLIM;
            }
        }
        return new TextureData(skinUrl, capeUrl, model);
    }

    private static NativeImage downloadImage(String url) throws Exception {
        try (InputStream in = URI.create(url).toURL().openStream()) {
            return NativeImage.read(in);
        }
    }

    private static void applyTextures(String username, NativeImage skinImage, NativeImage capeImage, TextureData data) {
        Minecraft.getInstance().execute(() -> {
            try {
                String key = username.toLowerCase(Locale.ROOT);

                Identifier skinId = Identifier.fromNamespaceAndPath("identityswap", "fake_skin_" + key);
                NativeImage finalSkin = convertLegacySkinIfNeeded(skinImage, data.skinUrl);
                Minecraft.getInstance().getTextureManager().register(
                        skinId,
                        new DynamicTexture(() -> "identityswap_skin_" + username, finalSkin)
                );
                currentSkinId.set(skinId);

                ClientAsset.Texture skinAsset = new ClientAsset.DownloadedTexture(skinId, data.skinUrl);
                ClientAsset.Texture capeAsset = null;

                if (capeImage != null) {
                    Identifier capeId = Identifier.fromNamespaceAndPath("identityswap", "fake_cape_" + key);
                    Minecraft.getInstance().getTextureManager().register(
                            capeId,
                            new DynamicTexture(() -> "identityswap_cape_" + username, capeImage)
                    );
                    currentCapeId.set(capeId);
                    capeAsset = new ClientAsset.DownloadedTexture(capeId, data.capeUrl);
                }

                currentSkin.set(new PlayerSkin(skinAsset, capeAsset, null, data.model, false));
            } catch (Throwable t) {
                IdentityswapClient.LOGGER.error("Failed applying textures for {}", username, t);
            }
        });
    }

    private static String extractTexturesProperty(JsonObject profile) {
        if (!profile.has("properties")) return null;
        for (var elem : profile.getAsJsonArray("properties")) {
            var obj = elem.getAsJsonObject();
            if ("textures".equals(obj.get("name").getAsString())) {
                return obj.get("value").getAsString();
            }
        }
        return null;
    }

    private record TextureData(String skinUrl, String capeUrl, PlayerModelType model) {}
}