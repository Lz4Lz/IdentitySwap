package me.laz.identityswap.client.mixin;

import me.laz.identityswap.client.identity.IdentityManager;
import me.laz.identityswap.client.identity.SkinManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {

    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void identityswap_onGetSkin(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;

        if (self == client.player && IdentityManager.isActive()) {
            SkinTextures textures = SkinManager.getSkinTextures();

            if (textures == null) {
                textures = DefaultSkinHelper.getSkinTextures(self.getUuid());
            }
            cir.setReturnValue(textures);
        }
    }
}
