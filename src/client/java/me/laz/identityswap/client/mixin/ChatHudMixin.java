package me.laz.identityswap.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import me.laz.identityswap.client.identity.IdentityManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static me.laz.identityswap.client.util.TextReplaceUtil.replacePlayerName;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin {

    @Shadow public abstract void addMessage(Text message);

    @Inject(
            method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onAddMessage3(Text message, MessageSignatureData signatureData, MessageIndicator indicator, CallbackInfo ci,
                               @Local(argsOnly = true) LocalRef<Text> messageRef) {
        if (!IdentityManager.isActive()) return;

        String real = MinecraftClient.getInstance().getSession().getUsername();
        String fake = IdentityManager.getName();

        if (!message.getString().contains(real)) return;

        Text replaced = replacePlayerName(message, real, fake);

        if (!replaced.getString().equals(message.getString())) {
            messageRef.set(replaced);
        }
    }
}