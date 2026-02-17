package me.laz.identityswap.client.mixin;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.PlayerSkinTextureDownloader;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/*
* For legacy skin support, although Notches skin is still broken.
* */
@Mixin(PlayerSkinTextureDownloader.class)
public interface PlayerSkinTextureDownloaderAccessor {

    @Invoker("remapTexture")
    static NativeImage identityswap$remapTexture(NativeImage image, String uri) {
        throw new AssertionError();
    }
}
