package me.laz.identityswap.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import me.laz.identityswap.client.identity.IdentityManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static me.laz.identityswap.client.util.TextReplaceUtil.replacePlayerName;

@Mixin(ChatComponent.class)
public abstract class ChatHudMixin {

    @Inject(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
            at = @At("HEAD")
    )
    private void onAddMessage(
            Component message,
            MessageSignature signature,
            GuiMessageSource source,
            GuiMessageTag indicator,
            CallbackInfo ci,
            @Local(argsOnly = true, name = "contents") LocalRef<Component> messageRef
    ) {
        if (!IdentityManager.isActive()) {
            return;
        }

        String real = Minecraft.getInstance().getUser().getName();
        String fake = IdentityManager.getName();

        if (!message.getString().contains(real)) {
            return;
        }

        Component replaced = replacePlayerName(message, real, fake);

        if (!replaced.getString().equals(message.getString())) {
            messageRef.set(replaced);
        }
    }
}