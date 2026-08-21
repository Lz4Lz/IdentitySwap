package me.laz.identityswap.client.commands;

import net.minecraft.client.Minecraft;
import com.mojang.brigadier.arguments.StringArgumentType;
import me.laz.identityswap.client.identity.IdentityManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

// Might change to dot commands hmm

public class IdentityCommand {

    public static void register() {

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {

            dispatcher.register(ClientCommands.literal("identity")
                    .executes(ctx -> {
                        var source = ctx.getSource();
                        source.sendFeedback(
                                Component.literal("Usage: /identity <name> | off")
                                        .withStyle(ChatFormatting.AQUA)
                        );
                        return 1;
                    })
                    .then(ClientCommands.argument("name", StringArgumentType.word())
                            .executes(ctx -> {

                                Minecraft client = Minecraft.getInstance();

                                if (client.player == null) return 0;
                                var source = ctx.getSource();

                                String name = StringArgumentType.getString(ctx, "name");

                                // Added to not make unnecessary HTTP requests.
                                if (client.player.getName().getString().equalsIgnoreCase(name)) {

                                    if (IdentityManager.isActive()) {
                                        IdentityManager.clearIdentity();
                                        source.sendFeedback(
                                                Component.literal("Changed back to you.")
                                                        .withStyle(ChatFormatting.GREEN)
                                        );
                                        return 1;
                                    }

                                    source.sendFeedback(
                                            Component.literal("You are you.")
                                                    .withStyle(ChatFormatting.GREEN)
                                    );
                                    return 1;
                                }

                                if (IdentityManager.setIdentity(name)) {
                                    source.sendFeedback(
                                            Component.literal("Please wait, another skin is loading.")
                                                    .withStyle(ChatFormatting.YELLOW)
                                    );
                                    return 1;
                                }

                                source.sendFeedback(
                                        Component.literal("Identity set to: " + name)
                                                .withStyle(ChatFormatting.GREEN)
                                );

                                return 1;
                            }))
                    .then(ClientCommands.literal("off")
                            .executes(ctx -> {
                                IdentityManager.clearIdentity();

                                var source = ctx.getSource();
                                source.sendFeedback(
                                        Component.literal("Identity cleared.")
                                                .withStyle(ChatFormatting.RED)
                                );
                                return 1;
                            }))
            );
        });
    }
}