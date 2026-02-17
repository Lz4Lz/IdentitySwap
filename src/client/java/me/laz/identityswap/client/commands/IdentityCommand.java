package me.laz.identityswap.client.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import me.laz.identityswap.client.identity.IdentityManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class IdentityCommand {

    public static void register() {

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {

            dispatcher.register(ClientCommandManager.literal("identity")
                            .executes(ctx -> {
                                var source = ctx.getSource();
                                source.sendFeedback(Text.literal("Usage: /identity <name> | off").formatted(Formatting.AQUA));
                                return 1;
                            })
                            .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                    .executes(ctx -> {
                                        String name = StringArgumentType.getString(ctx, "name");
                                        IdentityManager.setIdentity(name);
                                        var source = ctx.getSource();
                                        source.sendFeedback(Text.literal("Identity set to: " + name).formatted(Formatting.GREEN));
                                        return 1;
                                    }))
                            .then(ClientCommandManager.literal("off")
                                    .executes(ctx -> {
                                        IdentityManager.clearIdentity();
                                        var source = ctx.getSource();
                                        source.sendFeedback(Text.literal("Identity cleared.").formatted(Formatting.RED));
                                        return 1;
                                    }))
            );
        });
    }
}