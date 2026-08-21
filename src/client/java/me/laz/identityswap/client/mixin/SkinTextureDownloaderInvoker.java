package me.laz.identityswap.client.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/*
* For legacy skin support
* https://aldak.netlify.app/javadoc/26.2.x/net/minecraft/client/renderer/texture/skintexturedownloader
* */

@Mixin(SkinTextureDownloader.class)
public interface SkinTextureDownloaderInvoker {

    @Invoker("processLegacySkin")
    static NativeImage identityswap$processLegacySkin(
            NativeImage image,
            String uri
    ) {
        throw new AssertionError();
    }

    @Invoker("doNotchTransparencyHack")
    static void identityswap$doNotchTransparencyHack(
            NativeImage image,
            int minX,
            int minY,
            int maxX,
            int maxY
    ) {
        throw new AssertionError();
    }

    @Invoker("setNoAlpha")
    static void identityswap$setNoAlpha(
            NativeImage image,
            int minX,
            int minY,
            int maxX,
            int maxY
    ) {
        throw new AssertionError();
    }
}