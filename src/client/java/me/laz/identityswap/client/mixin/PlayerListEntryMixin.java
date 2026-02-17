package me.laz.identityswap.client.mixin;

import me.laz.identityswap.client.identity.IdentityManager;
import me.laz.identityswap.client.identity.SkinManager;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.MinecraftClient;

@Mixin(PlayerListEntry.class)
public class PlayerListEntryMixin {

    @Inject(
            method = "getSkinTextures",
            at = @At("HEAD"),
            cancellable = true
    )
    private void identityswap_overrideEntrySkin(CallbackInfoReturnable<SkinTextures> cir) {
        PlayerListEntry self = (PlayerListEntry) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!IdentityManager.isActive() || client == null) return;

        if (client.player != null && self.getProfile().id().equals(client.player.getUuid())) {
            SkinTextures custom = SkinManager.getSkinTextures();
            if (custom != null) {
                cir.setReturnValue(custom);
            }
        }
    }
}
