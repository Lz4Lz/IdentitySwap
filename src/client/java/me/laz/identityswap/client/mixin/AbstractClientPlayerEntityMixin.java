package me.laz.identityswap.client.mixin;

import me.laz.identityswap.client.identity.IdentityManager;
import me.laz.identityswap.client.identity.SkinManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerEntityMixin {

    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void identityswap_onGetSkin(CallbackInfoReturnable<PlayerSkin> cir) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        Minecraft client = Minecraft.getInstance();
        if (client == null) return;

        if (self == client.player && IdentityManager.isActive()) {
            PlayerSkin textures = SkinManager.getSkinTextures();

            if (textures == null) {
                textures = DefaultPlayerSkin.get(self.getUUID());
            }
            cir.setReturnValue(textures);
        }
    }
}
