package me.laz.identityswap.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import me.laz.identityswap.client.commands.IdentityCommand;

public class IdentityswapClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("IdentitySwap");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initialized.");
        IdentityCommand.register();
    }
}
