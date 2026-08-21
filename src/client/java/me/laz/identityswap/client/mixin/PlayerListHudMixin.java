package me.laz.identityswap.client.mixin;

import me.laz.identityswap.client.identity.IdentityManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
//import net.minecraft.scoreboard.*;
import net.minecraft.world.scores.PlayerTeam;

import static me.laz.identityswap.client.util.TextReplaceUtil.replacePlayerName;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerListHudMixin {
    @Inject(
            method = "getNameForDisplay",
            at = @At("HEAD"),
            cancellable = true
    )
    private void identitySwap$replaceName(PlayerInfo entry, CallbackInfoReturnable<Component> cir) {
        Minecraft client = Minecraft.getInstance();
        if (!IdentityManager.isActive() || client.player == null) return;
        if (!entry.getProfile().id().equals(client.player.getUUID())) return;

        Component original = entry.getTabListDisplayName();
        String originalName = entry.getProfile().name();
        String fakeName = IdentityManager.getName();

        if (original != null) {
            Component replaced = replacePlayerName(original, originalName, fakeName);
            cir.setReturnValue(replaced);
        } else {
            PlayerTeam team = entry.getTeam();
            Component replaced = (team == null) ? Component.literal(fakeName) : PlayerTeam.formatNameForTeam(team, Component.literal(fakeName));
            cir.setReturnValue(replaced);
        }
    }
}