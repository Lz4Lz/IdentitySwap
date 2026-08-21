package me.laz.identityswap.client.mixin;

import me.laz.identityswap.client.identity.IdentityManager;
import me.laz.identityswap.client.identity.SkinManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public class PlayerListEntryMixin {

    @Inject(
            method = "getSkin",
            at = @At("HEAD"),
            cancellable = true
    )
    private void identityswap_overrideEntrySkin(CallbackInfoReturnable<PlayerSkin> cir) {
        PlayerInfo self = (PlayerInfo) (Object) this;
        Minecraft client = Minecraft.getInstance();
        if (!IdentityManager.isActive() || client == null) return;

        if (client.player != null && self.getProfile().id().equals(client.player.getUUID())) {
            PlayerSkin custom = SkinManager.getSkinTextures();
            if (custom != null) {
                cir.setReturnValue(custom);
            }
        }
    }
}
