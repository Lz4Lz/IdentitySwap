package me.laz.identityswap.client.mixin;

import me.laz.identityswap.client.identity.IdentityManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.scoreboard.*;

import static me.laz.identityswap.client.util.TextReplaceUtil.replacePlayerName;

@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
    @Inject(
            method = "getPlayerName",
            at = @At("HEAD"),
            cancellable = true
    )
    private void identitySwap$replaceName(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!IdentityManager.isActive() || client.player == null) return;
        if (!entry.getProfile().id().equals(client.player.getUuid())) return;

        Text original = entry.getDisplayName();
        String originalName = entry.getProfile().name();
        String fakeName = IdentityManager.getName();

        if (original != null) {
            Text replaced = replacePlayerName(original, originalName, fakeName);
            cir.setReturnValue(replaced);
        } else {
            Team team = entry.getScoreboardTeam();
            Text replaced = (team == null) ? Text.literal(fakeName) : Team.decorateName(team, Text.literal(fakeName));
            cir.setReturnValue(replaced);
        }
    }
}